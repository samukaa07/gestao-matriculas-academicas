package br.com.gestaomatriculasacademicas.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato padrao de resposta de erro devolvido pela API, para que o
 * consumidor sempre saiba onde procurar a causa do problema.
 */
public record ErroResposta(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<String> detalhes
) {
    public ErroResposta(int status, String erro, String mensagem, String caminho) {
        this(LocalDateTime.now(), status, erro, mensagem, caminho, List.of());
    }

    public ErroResposta(int status, String erro, String mensagem, String caminho, List<String> detalhes) {
        this(LocalDateTime.now(), status, erro, mensagem, caminho, detalhes);
    }
}

