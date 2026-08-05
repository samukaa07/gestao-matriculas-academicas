package br.com.gestaomatriculasacademicas.exception;

/**
 * Lancada quando um recurso (aluno, curso, disciplina, turma ou matricula) nao e encontrado.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}

