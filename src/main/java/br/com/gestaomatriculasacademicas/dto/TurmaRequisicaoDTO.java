package br.com.gestaomatriculasacademicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TurmaRequisicaoDTO(

        @NotBlank(message = "o código é obrigatório")
        String codigo,

        @NotBlank(message = "o semestre é obrigatório")
        String semestre,

        @NotNull(message = "a capacidade máxima é obrigatória")
        @Positive(message = "a capacidade máxima deve ser maior que zero")
        Integer capacidadeMaxima,

        @NotNull(message = "a disciplina é obrigatória")
        Long disciplinaId
) {
}

