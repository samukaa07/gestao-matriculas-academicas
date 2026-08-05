package br.com.gestaomatriculasacademicas.dto;

import br.com.gestaomatriculasacademicas.model.StatusTurma;
import br.com.gestaomatriculasacademicas.model.Turma;

public record TurmaRespostaDTO(
        Long id,
        String codigo,
        String semestre,
        Integer capacidadeMaxima,
        Integer vagasOcupadas,
        Integer vagasDisponiveis,
        StatusTurma status,
        Long disciplinaId,
        String nomeDisciplina
) {
    public static TurmaRespostaDTO deEntidade(Turma turma) {
        return new TurmaRespostaDTO(
                turma.getId(),
                turma.getCodigo(),
                turma.getSemestre(),
                turma.getCapacidadeMaxima(),
                turma.getVagasOcupadas(),
                turma.getCapacidadeMaxima() - turma.getVagasOcupadas(),
                turma.getStatus(),
                turma.getDisciplina().getId(),
                turma.getDisciplina().getNome()
        );
    }
}

