package br.com.gestaomatriculasacademicas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DisciplinaRequisicaoDTO(

        @NotBlank(message = "o nome é obrigatório")
        String nome,

        @NotBlank(message = "o código é obrigatório")
        String codigo,

        @NotNull(message = "a carga horária é obrigatória")
        @Positive(message = "a carga horária deve ser maior que zero")
        Integer cargaHoraria,

        @NotNull(message = "o curso é obrigatório")
        Long cursoId
) {
}

