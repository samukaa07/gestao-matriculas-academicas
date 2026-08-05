package br.com.gestaomatriculasacademicas.dto;

import br.com.gestaomatriculasacademicas.model.Curso;

public record CursoRespostaDTO(
        Long id,
        String nome,
        String codigo,
        Integer cargaHoraria
) {
    public static CursoRespostaDTO deEntidade(Curso curso) {
        return new CursoRespostaDTO(curso.getId(), curso.getNome(), curso.getCodigo(), curso.getCargaHoraria());
    }
}

