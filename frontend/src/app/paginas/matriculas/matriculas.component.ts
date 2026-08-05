import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Matricula } from '../../modelos/matricula';
import { Aluno } from '../../modelos/aluno';
import { Turma } from '../../modelos/turma';
import { MatriculaService } from '../../servicos/matricula.service';
import { AlunoService } from '../../servicos/aluno.service';
import { TurmaService } from '../../servicos/turma.service';
import { extrairMensagemDeErro } from '../../utilitarios/erro';

@Component({
  selector: 'app-matriculas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './matriculas.component.html',
  styleUrl: './matriculas.component.scss'
})
export class MatriculasComponent implements OnInit {

  matriculas: Matricula[] = [];
  alunos: Aluno[] = [];
  turmas: Turma[] = [];
  carregando = false;
  mensagemErro = '';
  mensagemSucesso = '';

  filtroAlunoId: number | null = null;
  filtroTurmaId: number | null = null;

  private readonly matriculaService = inject(MatriculaService);
  private readonly alunoService = inject(AlunoService);
  private readonly turmaService = inject(TurmaService);
  private readonly fb = inject(FormBuilder);

  formulario = this.fb.group({
    alunoId: [null as number | null, Validators.required],
    turmaId: [null as number | null, Validators.required]
  });

  ngOnInit(): void {
    this.alunoService.listar().subscribe({ next: (dados) => (this.alunos = dados) });
    this.turmaService.listar().subscribe({ next: (dados) => (this.turmas = dados) });
    this.carregarLista();
  }

  carregarLista(): void {
    this.carregando = true;

    let observable = this.matriculaService.listar();
    if (this.filtroAlunoId) {
      observable = this.matriculaService.listarPorAluno(this.filtroAlunoId);
    } else if (this.filtroTurmaId) {
      observable = this.matriculaService.listarPorTurma(this.filtroTurmaId);
    }

    observable.subscribe({
      next: (dados) => {
        this.matriculas = dados;
        this.carregando = false;
      },
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
        this.carregando = false;
      }
    });
  }

  aplicarFiltroPorAluno(): void {
    this.filtroTurmaId = null;
    this.carregarLista();
  }

  aplicarFiltroPorTurma(): void {
    this.filtroAlunoId = null;
    this.carregarLista();
  }

  limparFiltros(): void {
    this.filtroAlunoId = null;
    this.filtroTurmaId = null;
    this.carregarLista();
  }

  matricular(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.mensagemErro = '';
    this.mensagemSucesso = '';
    const dados = this.formulario.getRawValue() as { alunoId: number; turmaId: number };

    this.matriculaService.matricular(dados).subscribe({
      next: () => {
        this.mensagemSucesso = 'Matrícula realizada com sucesso, aguardando confirmação.';
        this.formulario.reset();
        this.carregarLista();
      },
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
      }
    });
  }

  confirmar(matricula: Matricula): void {
    if (!matricula.id) {
      return;
    }
    this.mensagemErro = '';
    this.matriculaService.confirmar(matricula.id).subscribe({
      next: () => this.carregarLista(),
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
      }
    });
  }

  cancelar(matricula: Matricula): void {
    if (!matricula.id || !confirm('Deseja realmente cancelar esta matricula?')) {
      return;
    }
    this.mensagemErro = '';
    this.matriculaService.cancelar(matricula.id).subscribe({
      next: () => this.carregarLista(),
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
      }
    });
  }
}






