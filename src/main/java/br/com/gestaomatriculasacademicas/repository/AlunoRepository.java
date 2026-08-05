package br.com.gestaomatriculasacademicas.repository;

import br.com.gestaomatriculasacademicas.model.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    Optional<Aluno> findByEmail(String email);
}

