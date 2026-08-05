package br.com.gestaomatriculasacademicas.repository;

import br.com.gestaomatriculasacademicas.model.Disciplina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DisciplinaRepository extends JpaRepository<Disciplina, Long> {

    boolean existsByCodigo(String codigo);

    List<Disciplina> findByCursoId(Long cursoId);

    @Query("select d from Disciplina d join fetch d.curso")
    List<Disciplina> buscarTodasComCurso();

    @Query("select d from Disciplina d join fetch d.curso where d.id = :id")
    Optional<Disciplina> buscarComCurso(Long id);
}


