package br.com.gestaomatriculasacademicas.repository;

import br.com.gestaomatriculasacademicas.model.Matricula;
import br.com.gestaomatriculasacademicas.model.StatusMatricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    @Query("select m from Matricula m join fetch m.aluno join fetch m.turma t join fetch t.disciplina where m.aluno.id = :alunoId")
    List<Matricula> findByAlunoId(Long alunoId);

    @Query("select m from Matricula m join fetch m.aluno join fetch m.turma t join fetch t.disciplina where m.turma.id = :turmaId")
    List<Matricula> findByTurmaId(Long turmaId);

    @Query("select m from Matricula m join fetch m.aluno join fetch m.turma t join fetch t.disciplina where m.id = :id")
    Optional<Matricula> buscarComAlunoETurma(Long id);

    @Query("select m from Matricula m join fetch m.aluno join fetch m.turma t join fetch t.disciplina")
    List<Matricula> buscarTodasComAlunoETurma();

    Optional<Matricula> findByAlunoIdAndTurmaIdAndStatusNot(Long alunoId, Long turmaId, StatusMatricula status);
}


