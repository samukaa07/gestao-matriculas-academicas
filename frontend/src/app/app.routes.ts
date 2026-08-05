import { Routes } from '@angular/router';
import { AlunosComponent } from './paginas/alunos/alunos.component';
import { CursosComponent } from './paginas/cursos/cursos.component';
import { DisciplinasComponent } from './paginas/disciplinas/disciplinas.component';
import { TurmasComponent } from './paginas/turmas/turmas.component';
import { MatriculasComponent } from './paginas/matriculas/matriculas.component';

export const routes: Routes = [
  { path: '', redirectTo: 'matriculas', pathMatch: 'full' },
  { path: 'alunos', component: AlunosComponent },
  { path: 'cursos', component: CursosComponent },
  { path: 'disciplinas', component: DisciplinasComponent },
  { path: 'turmas', component: TurmasComponent },
  { path: 'matriculas', component: MatriculasComponent },
  { path: '**', redirectTo: 'matriculas' }
];
