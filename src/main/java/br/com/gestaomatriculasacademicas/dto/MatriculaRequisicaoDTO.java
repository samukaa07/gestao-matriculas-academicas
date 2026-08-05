package br.com.gestaomatriculasacademicas.dto;

import jakarta.validation.constraints.NotNull;

public record MatriculaRequisicaoDTO(

        @NotNull(message = "o aluno é obrigatório")
        Long alunoId,

        @NotNull(message = "a turma é obrigatória")
        Long turmaId
) {
}

