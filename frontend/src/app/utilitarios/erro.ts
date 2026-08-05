import { HttpErrorResponse } from '@angular/common/http';
import { ErroResposta } from '../modelos/erro-resposta';

/**
 * Extrai uma mensagem amigável a partir do erro padronizado devolvido pela API.
 */
export function extrairMensagemDeErro(erro: HttpErrorResponse): string {
  const corpo = erro.error as ErroResposta | undefined;

  if (corpo?.mensagem) {
    if (corpo.detalhes && corpo.detalhes.length > 0) {
      return `${corpo.mensagem}: ${corpo.detalhes.join(', ')}`;
    }
    return corpo.mensagem;
  }

  if (erro.status === 0) {
    return 'Não foi possível conectar com o servidor. Verifique se a API está em execução.';
  }

  return 'Ocorreu um erro inesperado. Tente novamente.';
}

