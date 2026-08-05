package br.com.gestaomatriculasacademicas.repository;

import br.com.gestaomatriculasacademicas.model.Turma;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TurmaRepository extends JpaRepository<Turma, Long> {

    boolean existsByCodigo(String codigo);

    @Query("select t from Turma t join fetch t.disciplina where t.disciplina.id = :disciplinaId")
    List<Turma> findByDisciplinaId(Long disciplinaId);

    @Query("select t from Turma t join fetch t.disciplina")
    List<Turma> buscarTodasComDisciplina();

    @Query("select t from Turma t join fetch t.disciplina where t.id = :id")
    Optional<Turma> buscarComDisciplina(Long id);

    /**
     * Busca a turma com bloqueio pessimista para garantir que o controle de
     * vagas nao seja corrompido em confirmacoes concorrentes.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Turma t where t.id = :id")
    Optional<Turma> buscarComBloqueioParaAtualizacao(Long id);
}


