export type StatusTurma = 'ABERTA' | 'ENCERRADA' | 'CANCELADA';

export interface Turma {
  id?: number;
  codigo: string;
  semestre: string;
  capacidadeMaxima: number;
  vagasOcupadas?: number;
  vagasDisponiveis?: number;
  status?: StatusTurma;
  disciplinaId: number;
  nomeDisciplina?: string;
}

