import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Disciplina } from '../modelos/disciplina';

@Injectable({ providedIn: 'root' })
export class DisciplinaService {

  private readonly recurso = `${environment.apiUrl}/disciplinas`;

  constructor(private readonly http: HttpClient) {}

  listar(): Observable<Disciplina[]> {
    return this.http.get<Disciplina[]>(this.recurso);
  }

  buscarPorId(id: number): Observable<Disciplina> {
    return this.http.get<Disciplina>(`${this.recurso}/${id}`);
  }

  cadastrar(disciplina: Disciplina): Observable<Disciplina> {
    return this.http.post<Disciplina>(this.recurso, disciplina);
  }

  atualizar(id: number, disciplina: Disciplina): Observable<Disciplina> {
    return this.http.put<Disciplina>(`${this.recurso}/${id}`, disciplina);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.recurso}/${id}`);
  }
}

