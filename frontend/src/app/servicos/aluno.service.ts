import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Aluno } from '../modelos/aluno';

@Injectable({ providedIn: 'root' })
export class AlunoService {

  private readonly recurso = `${environment.apiUrl}/alunos`;

  constructor(private readonly http: HttpClient) {}

  listar(): Observable<Aluno[]> {
    return this.http.get<Aluno[]>(this.recurso);
  }

  buscarPorId(id: number): Observable<Aluno> {
    return this.http.get<Aluno>(`${this.recurso}/${id}`);
  }

  cadastrar(aluno: Aluno): Observable<Aluno> {
    return this.http.post<Aluno>(this.recurso, aluno);
  }

  atualizar(id: number, aluno: Aluno): Observable<Aluno> {
    return this.http.put<Aluno>(`${this.recurso}/${id}`, aluno);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.recurso}/${id}`);
  }
}

