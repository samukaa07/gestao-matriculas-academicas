import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Turma } from '../modelos/turma';

@Injectable({ providedIn: 'root' })
export class TurmaService {

  private readonly recurso = `${environment.apiUrl}/turmas`;

  constructor(private readonly http: HttpClient) {}

  listar(): Observable<Turma[]> {
    return this.http.get<Turma[]>(this.recurso);
  }

  buscarPorId(id: number): Observable<Turma> {
    return this.http.get<Turma>(`${this.recurso}/${id}`);
  }

  cadastrar(turma: Turma): Observable<Turma> {
    return this.http.post<Turma>(this.recurso, turma);
  }

  atualizar(id: number, turma: Turma): Observable<Turma> {
    return this.http.put<Turma>(`${this.recurso}/${id}`, turma);
  }

  encerrar(id: number): Observable<Turma> {
    return this.http.patch<Turma>(`${this.recurso}/${id}/encerrar`, {});
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.recurso}/${id}`);
  }
}

