package br.com.gestaomatriculasacademicas.dto;

import br.com.gestaomatriculasacademicas.model.Disciplina;

public record DisciplinaRespostaDTO(
        Long id,
        String nome,
        String codigo,
        Integer cargaHoraria,
        Long cursoId,
        String nomeCurso
) {
    public static DisciplinaRespostaDTO deEntidade(Disciplina disciplina) {
        return new DisciplinaRespostaDTO(
                disciplina.getId(),
                disciplina.getNome(),
                disciplina.getCodigo(),
                disciplina.getCargaHoraria(),
                disciplina.getCurso().getId(),
                disciplina.getCurso().getNome()
        );
    }
}

