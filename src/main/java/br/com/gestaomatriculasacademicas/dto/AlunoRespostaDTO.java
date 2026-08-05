package br.com.gestaomatriculasacademicas.dto;

import br.com.gestaomatriculasacademicas.model.Aluno;

import java.time.LocalDate;

public record AlunoRespostaDTO(
        Long id,
        String nome,
        String email,
        String cpf,
        LocalDate dataNascimento,
        Boolean ativo
) {
    public static AlunoRespostaDTO deEntidade(Aluno aluno) {
        return new AlunoRespostaDTO(
                aluno.getId(),
                aluno.getNome(),
                aluno.getEmail(),
                aluno.getCpf(),
                aluno.getDataNascimento(),
                aluno.getAtivo()
        );
    }
}

