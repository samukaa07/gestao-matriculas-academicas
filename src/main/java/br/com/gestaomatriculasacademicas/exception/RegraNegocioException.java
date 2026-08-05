package br.com.gestaomatriculasacademicas.exception;

/**
 * Lancada quando alguma regra de negocio do sistema academico e violada,
 * como matricula duplicada, turma sem vagas ou turma fechada.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}

