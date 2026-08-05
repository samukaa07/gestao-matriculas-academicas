import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Curso } from '../modelos/curso';

@Injectable({ providedIn: 'root' })
export class CursoService {

  private readonly recurso = `${environment.apiUrl}/cursos`;

  constructor(private readonly http: HttpClient) {}

  listar(): Observable<Curso[]> {
    return this.http.get<Curso[]>(this.recurso);
  }

  buscarPorId(id: number): Observable<Curso> {
    return this.http.get<Curso>(`${this.recurso}/${id}`);
  }

  cadastrar(curso: Curso): Observable<Curso> {
    return this.http.post<Curso>(this.recurso, curso);
  }

  atualizar(id: number, curso: Curso): Observable<Curso> {
    return this.http.put<Curso>(`${this.recurso}/${id}`, curso);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.recurso}/${id}`);
  }
}

