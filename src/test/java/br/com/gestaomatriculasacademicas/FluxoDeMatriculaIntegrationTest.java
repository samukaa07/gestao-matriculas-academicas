package br.com.gestaomatriculasacademicas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integracao do fluxo completo de matricula, subindo o contexto
 * do Spring com banco H2 em memoria (perfil "test") e chamando a API real via HTTP.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@SuppressWarnings("unchecked")
class FluxoDeMatriculaIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private Long alunoId;
    private Long turmaId;

    private static Long idDe(Map<String, Object> corpo) {
        return ((Number) corpo.get("id")).longValue();
    }

    @BeforeEach
    void configurarCenario() {
        Map<String, Object> aluno = Map.of(
                "nome", "Maria Souza",
                "email", "maria" + System.nanoTime() + "@teste.com",
                "cpf", String.valueOf(System.nanoTime()).substring(0, 11),
                "dataNascimento", LocalDate.of(2000, 5, 10).toString()
        );
        ResponseEntity<Map> respostaAluno = restTemplate.postForEntity("/api/alunos", aluno, Map.class);
        assertThat(respostaAluno.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        alunoId = idDe(respostaAluno.getBody());

        Map<String, Object> curso = Map.of(
                "nome", "Ciencia da Computacao",
                "codigo", "CC" + System.nanoTime(),
                "cargaHoraria", 3200
        );
        ResponseEntity<Map> respostaCurso = restTemplate.postForEntity("/api/cursos", curso, Map.class);
        Long cursoId = idDe(respostaCurso.getBody());

        Map<String, Object> disciplina = Map.of(
                "nome", "Algoritmos",
                "codigo", "ALG" + System.nanoTime(),
                "cargaHoraria", 80,
                "cursoId", cursoId
        );
        ResponseEntity<Map> respostaDisciplina = restTemplate.postForEntity("/api/disciplinas", disciplina, Map.class);
        Long disciplinaId = idDe(respostaDisciplina.getBody());

        Map<String, Object> turma = Map.of(
                "codigo", "T" + System.nanoTime(),
                "semestre", "2026.1",
                "capacidadeMaxima", 1,
                "disciplinaId", disciplinaId
        );
        ResponseEntity<Map> respostaTurma = restTemplate.postForEntity("/api/turmas", turma, Map.class);
        turmaId = idDe(respostaTurma.getBody());
    }

    @Test
    void deveMatricularConfirmarECancelarLiberandoAVaga() {
        Map<String, Object> requisicao = Map.of("alunoId", alunoId, "turmaId", turmaId);

        ResponseEntity<Map> respostaMatricula = restTemplate.postForEntity("/api/matriculas", requisicao, Map.class);
        assertThat(respostaMatricula.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(respostaMatricula.getBody().get("status")).isEqualTo("PENDENTE");
        Long matriculaId = idDe(respostaMatricula.getBody());

        ResponseEntity<Map> respostaConfirmar = restTemplate.exchange(
                "/api/matriculas/{id}/confirmar", HttpMethod.PATCH, null, Map.class, matriculaId);
        assertThat(respostaConfirmar.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respostaConfirmar.getBody().get("status")).isEqualTo("CONFIRMADA");

        ResponseEntity<Map> respostaTurma = restTemplate.getForEntity("/api/turmas/{id}", Map.class, turmaId);
        assertThat(respostaTurma.getBody().get("vagasOcupadas")).isEqualTo(1);
        assertThat(respostaTurma.getBody().get("vagasDisponiveis")).isEqualTo(0);

        ResponseEntity<Map> respostaCancelar = restTemplate.exchange(
                "/api/matriculas/{id}/cancelar", HttpMethod.PATCH, null, Map.class, matriculaId);
        assertThat(respostaCancelar.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respostaCancelar.getBody().get("status")).isEqualTo("CANCELADA");

        ResponseEntity<Map> respostaTurmaFinal = restTemplate.getForEntity("/api/turmas/{id}", Map.class, turmaId);
        assertThat(respostaTurmaFinal.getBody().get("vagasOcupadas")).isEqualTo(0);
    }

    @Test
    void naoDeveMatricularDuasVezesNaMesmaTurma() {
        Map<String, Object> requisicao = Map.of("alunoId", alunoId, "turmaId", turmaId);

        ResponseEntity<Map> primeira = restTemplate.postForEntity("/api/matriculas", requisicao, Map.class);
        assertThat(primeira.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<Map> segunda = restTemplate.postForEntity("/api/matriculas", requisicao, Map.class);
        assertThat(segunda.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(segunda.getBody().get("mensagem")).isEqualTo("o aluno já possui uma matrícula ativa nesta turma");
    }

    @Test
    void naoDeveConfirmarQuandoTurmaEstaLotada() {
        // turma criada com capacidadeMaxima = 1

        Map<String, Object> aluno2 = Map.of(
                "nome", "Pedro Lima",
                "email", "pedro" + System.nanoTime() + "@teste.com",
                "cpf", String.valueOf(System.nanoTime()).substring(0, 11),
                "dataNascimento", LocalDate.of(1999, 1, 1).toString()
        );
        ResponseEntity<Map> respostaAluno2 = restTemplate.postForEntity("/api/alunos", aluno2, Map.class);
        Long aluno2Id = idDe(respostaAluno2.getBody());

        ResponseEntity<Map> respostaM1 = restTemplate.postForEntity(
                "/api/matriculas", Map.of("alunoId", alunoId, "turmaId", turmaId), Map.class);
        Long matricula1Id = idDe(respostaM1.getBody());

        ResponseEntity<Map> respostaM2 = restTemplate.postForEntity(
                "/api/matriculas", Map.of("alunoId", aluno2Id, "turmaId", turmaId), Map.class);
        Long matricula2Id = idDe(respostaM2.getBody());

        ResponseEntity<Map> confirmar1 = restTemplate.exchange(
                "/api/matriculas/{id}/confirmar", HttpMethod.PATCH, null, Map.class, matricula1Id);
        assertThat(confirmar1.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<Map> confirmar2 = restTemplate.exchange(
                "/api/matriculas/{id}/confirmar", HttpMethod.PATCH, null, Map.class, matricula2Id);
        assertThat(confirmar2.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(confirmar2.getBody().get("mensagem")).isEqualTo("não há vagas disponíveis nesta turma");
    }
}


