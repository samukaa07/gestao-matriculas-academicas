package br.com.gestaomatriculasacademicas.repository;

import br.com.gestaomatriculasacademicas.model.Curso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    boolean existsByCodigo(String codigo);
}

