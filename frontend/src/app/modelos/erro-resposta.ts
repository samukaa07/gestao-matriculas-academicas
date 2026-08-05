export interface ErroResposta {
  timestamp: string;
  status: number;
  erro: string;
  mensagem: string;
  caminho: string;
  detalhes?: string[];
}

