package br.com.gestaomatriculasacademicas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record AlunoRequisicaoDTO(

        @NotBlank(message = "o nome é obrigatório")
        String nome,

        @NotBlank(message = "o email é obrigatório")
        @Email(message = "informe um email válido")
        String email,

        @NotBlank(message = "o cpf é obrigatório")
        String cpf,

        @NotNull(message = "a data de nascimento é obrigatória")
        @Past(message = "a data de nascimento deve estar no passado")
        LocalDate dataNascimento
) {
}

