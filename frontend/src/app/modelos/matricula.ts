export type StatusMatricula = 'PENDENTE' | 'CONFIRMADA' | 'CANCELADA';

export interface Matricula {
  id?: number;
  alunoId: number;
  nomeAluno?: string;
  turmaId: number;
  codigoTurma?: string;
  status?: StatusMatricula;
  dataMatricula?: string;
  dataAtualizacao?: string;
}

export interface NovaMatricula {
  alunoId: number;
  turmaId: number;
}

