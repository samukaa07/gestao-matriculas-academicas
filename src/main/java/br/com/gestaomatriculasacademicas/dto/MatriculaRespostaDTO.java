package br.com.gestaomatriculasacademicas.dto;

import br.com.gestaomatriculasacademicas.model.Matricula;
import br.com.gestaomatriculasacademicas.model.StatusMatricula;

import java.time.LocalDateTime;

public record MatriculaRespostaDTO(
        Long id,
        Long alunoId,
        String nomeAluno,
        Long turmaId,
        String codigoTurma,
        StatusMatricula status,
        LocalDateTime dataMatricula,
        LocalDateTime dataAtualizacao
) {
    public static MatriculaRespostaDTO deEntidade(Matricula matricula) {
        return new MatriculaRespostaDTO(
                matricula.getId(),
                matricula.getAluno().getId(),
                matricula.getAluno().getNome(),
                matricula.getTurma().getId(),
                matricula.getTurma().getCodigo(),
                matricula.getStatus(),
                matricula.getDataMatricula(),
                matricula.getDataAtualizacao()
        );
    }
}

