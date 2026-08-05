# Gestao de Matriculas Academicas

Sistema de gestao academica para cadastro de alunos, cursos, disciplinas e turmas, com controle
completo do fluxo de matricula (pendente, confirmada, cancelada) e das vagas de cada turma.

Desenvolvido como desafio tecnico para a vaga de Desenvolvedor(a) Pleno Full Stack.

## Tecnologias utilizadas

**Backend**
- Java 21 + Spring Boot 3.3.5 
- Spring Data JPA / Hibernate
- Flyway (versionamento do banco de dados)
- Bean Validation (`spring-boot-starter-validation`)
- springdoc-openapi (Swagger UI)
- PostgreSQL (producao) / H2 (testes)
- JUnit 5, Mockito, AssertJ
- Lombok

**Frontend**
- Angular 18 (standalone components, sem NgModules)
- TypeScript, RxJS
- Reactive Forms
- Nginx (para servir os arquivos estaticos em producao e fazer proxy para a API)

**Infraestrutura**
- Docker + Docker Compose (Postgres, API e Frontend)

## Estrutura do projeto

```
gestao-matriculas-academicas/
├── src/main/java/.../
│   ├── controller/    -> camada REST (recebe requisicoes HTTP)
│   ├── dto/            -> objetos de entrada/saida da API (nunca expoe a entidade JPA)
│   ├── service/         -> regras de negocio e orquestracao das transacoes
│   ├── model/           -> entidades JPA (Aluno, Curso, Disciplina, Turma, Matricula)
│   ├── repository/      -> interfaces Spring Data JPA
│   ├── exception/       -> excecoes de dominio + tratador global de erros
│   └── config/          -> configuracao do OpenAPI/Swagger
├── src/main/resources/db/migration/  -> scripts Flyway
├── src/test/java/...    -> testes unitarios e de integracao
├── frontend/            -> aplicacao Angular
├── docker-compose.yml
├── Dockerfile           -> build da API
└── frontend/Dockerfile  -> build do frontend (Nginx)
```

## Como rodar o projeto localmente

### Opcao 1: tudo via Docker Compose (recomendado)

Pre-requisito: Docker e Docker Compose instalados.

```bash
docker compose up --build
```

Isso vai subir 3 containers:
- `banco-de-dados`: Postgres 16 na porta `5432`
- `api`: backend Spring Boot na porta `8080`
- `frontend`: aplicacao Angular servida via Nginx na porta `4200`

Acesse:
- Frontend: http://localhost:4200
- API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html

O Flyway executa as migrations automaticamente na subida da API.

### Opcao 2: backend e frontend rodando manualmente

**Banco de dados** (via Docker, apenas o Postgres):
```bash
docker compose up banco-de-dados -d
```

**Backend**:
```bash
./mvnw spring-boot:run
```
A API sobe em `http://localhost:8080` usando as variaveis `DB_HOST`, `DB_PORT`, `DB_NAME`,
`DB_USER`, `DB_PASSWORD` (com valores padrao apontando para `localhost:5432/matriculas_db`).

**Frontend**:
```bash
cd frontend
npm install
npm start
```
A aplicacao sobe em `http://localhost:4200` e consome a API em `http://localhost:8080/api`
(configurado em `frontend/src/environments/environment.ts`).

## Como executar os testes automatizados

```bash
./mvnw test
```

Os testes usam o perfil `test` (`application-test.properties`) com banco H2 em memoria, entao
nao dependem do Postgres nem do Docker para rodar. Sao 14 testes no total:

- `MatriculaServiceTest`: testes unitarios (Mockito) cobrindo as regras criticas de matricula.
- `FluxoDeMatriculaIntegrationTest`: testes de integracao que sobem o contexto completo do Spring
  e chamam a API real via `TestRestTemplate`, validando o fluxo de ponta a ponta (cadastro,
  matricula, confirmacao, cancelamento e liberacao de vaga).
- `GestaoMatriculasAcademicasApplicationTests`: teste de contexto padrao do Spring Boot.

## Documentacao da API (Swagger/OpenAPI)

Com a API em execucao, acesse:
- Swagger UI: http://localhost:8080/swagger-ui.html
- Especificacao OpenAPI (JSON): http://localhost:8080/v3/api-docs

## Principais decisoes tecnicas

- **Separacao em camadas**: `controller` so recebe/traduz HTTP, `service` concentra toda a regra
  de negocio dentro de transacoes, `repository` cuida apenas de persistencia, e `dto` isola o
  contrato da API do modelo JPA (evita expor entidades e vazamento de lazy proxies no JSON).
- **DTOs com Java `record`**: reduz boilerplate e deixa claro o que e entrada (`RequisicaoDTO`) e
  o que e saida (`RespostaDTO`) de cada recurso.
- **Tratamento de erros centralizado** (`TratadorGlobalDeErros`, `@RestControllerAdvice`): toda
  excecao de dominio (`RegraNegocioException` -> 409, `RecursoNaoEncontradoException` -> 404,
  erros de validacao -> 400) e convertida em uma resposta JSON padronizada (`ErroResposta`) com
  timestamp, status, mensagem e detalhes de campo quando aplicavel. Erros nao mapeados caem em um
  handler generico que loga a stack trace completa (para diagnostico) e devolve 500 sem vazar
  detalhes internos ao cliente.
- **`open-in-view=false`**: desabilitado propositalmente para forcar que toda a query necessaria
  para montar a resposta seja feita dentro da transacao do `service`, evitando N+1 e
  `LazyInitializationException` silenciosos. Por isso os repositorios de leitura usam `JOIN FETCH`
  explicito (ex: `buscarComAlunoETurma`, `buscarComDisciplina`) sempre que o DTO de resposta precisa
  navegar por um relacionamento.
- **Flyway** para versionar o schema (`V1__criar_estrutura_inicial.sql`), evitando o uso de
  `ddl-auto=update` em producao (aqui esta como `validate`, ou seja, o schema real do banco tem
  que bater com o mapeamento JPA).

## Como a regra de vagas foi protegida

A regra mais critica do desafio ("uma turma possui limite de vagas" e "nao pode confirmar alem da
capacidade") foi protegida em duas camadas:

1. **Bloqueio pessimista no banco**: ao confirmar ou cancelar uma matricula, a turma e buscada com
   `SELECT ... FOR UPDATE` (`@Lock(LockModeType.PESSIMISTIC_WRITE)` no
   `TurmaRepository.buscarComBloqueioParaAtualizacao`). Isso impede que duas requisicoes
   concorrentes confirmem matriculas na mesma turma ao mesmo tempo e "furem" o limite de vagas
   por causa de uma leitura desatualizada (race condition classica de check-then-act).
2. **Validacao na regra de negocio**: dentro da transacao, o `MatriculaService` verifica
   `turma.temVagaDisponivel()` *depois* de obter o lock; se nao houver vaga, lanca
   `RegraNegocioException` e a transacao e revertida (nenhuma vaga e debitada, nenhuma matricula
   e confirmada).
3. Toda a operacao (buscar turma com lock -> validar vaga -> ocupar vaga -> mudar status da
   matricula) roda dentro de uma unica transacao (`@Transactional` no `MatriculaService`), entao
   qualquer falha no meio do caminho desfaz tudo (nao existe cenario de "vaga descontada mas
   matricula nao confirmada").

Outras regras de negocio implementadas:
- Um aluno so pode se matricular em turmas com `status = ABERTA`.
- Um aluno nao pode ter duas matriculas ativas (nao canceladas) na mesma turma
  (`findByAlunoIdAndTurmaIdAndStatusNot`).
- Confirmar so e permitido para matriculas `PENDENTE`.
- Cancelar uma matricula `CONFIRMADA` libera a vaga da turma; cancelar uma `PENDENTE` nao mexe nas
  vagas (nunca foram ocupadas).

## Como foram testadas as regras criticas de matricula

- `MatriculaServiceTest` (unitario, com Mockito) cobre isoladamente: turma fechada, matricula
  duplicada, criacao de matricula pendente, confirmacao com e sem vaga disponivel, confirmacao de
  matricula que nao esta pendente, cancelamento com e sem liberacao de vaga, cancelamento de
  matricula ja cancelada e busca de matricula inexistente.
- `FluxoDeMatriculaIntegrationTest` (integracao, banco H2 real) valida o fluxo completo via HTTP:
  cria aluno/curso/disciplina/turma (capacidade = 1), matricula, confirma, verifica que a turma
  ficou com `vagasOcupadas = 1` e `vagasDisponiveis = 0`, cancela e confirma que a vaga volta a
  ficar livre. Tambem valida os cenarios de erro: matricula duplicada (409) e confirmacao em turma
  lotada (409), checando inclusive a mensagem de erro devolvida pela API.

## Limitacoes conhecidas

- Nao ha autenticacao/autorizacao.
- Nao ha paginacao nas listagens (`GET /api/alunos`, `/api/turmas`, etc. retornam a lista
  completa) — para o volume de dados de um desafio tecnico isso nao e um problema, mas seria o
  primeiro ponto a evoluir em um cenario de producao.
- O frontend nao possui testes automatizados (unit tests de componentes Angular); o foco de
  testes ficou concentrado no backend, onde estao as regras de negocio criticas.
- Os formularios do frontend fazem validacao basica de campo obrigatorio; regras mais especificas
  (ex: formato de CPF) sao validadas apenas no backend e a mensagem de erro e exibida ao usuario.



