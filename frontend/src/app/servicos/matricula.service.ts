import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Matricula, NovaMatricula } from '../modelos/matricula';

@Injectable({ providedIn: 'root' })
export class MatriculaService {

  private readonly recurso = `${environment.apiUrl}/matriculas`;

  constructor(private readonly http: HttpClient) {}

  listar(): Observable<Matricula[]> {
    return this.http.get<Matricula[]>(this.recurso);
  }

  listarPorAluno(alunoId: number): Observable<Matricula[]> {
    return this.http.get<Matricula[]>(`${this.recurso}/aluno/${alunoId}`);
  }

  listarPorTurma(turmaId: number): Observable<Matricula[]> {
    return this.http.get<Matricula[]>(`${this.recurso}/turma/${turmaId}`);
  }

  matricular(dados: NovaMatricula): Observable<Matricula> {
    return this.http.post<Matricula>(this.recurso, dados);
  }

  confirmar(id: number): Observable<Matricula> {
    return this.http.patch<Matricula>(`${this.recurso}/${id}/confirmar`, {});
  }

  cancelar(id: number): Observable<Matricula> {
    return this.http.patch<Matricula>(`${this.recurso}/${id}/cancelar`, {});
  }
}

