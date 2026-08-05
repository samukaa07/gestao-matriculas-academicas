import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Turma } from '../../modelos/turma';
import { Disciplina } from '../../modelos/disciplina';
import { TurmaService } from '../../servicos/turma.service';
import { DisciplinaService } from '../../servicos/disciplina.service';
import { extrairMensagemDeErro } from '../../utilitarios/erro';

@Component({
  selector: 'app-turmas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './turmas.component.html',
  styleUrl: './turmas.component.scss'
})
export class TurmasComponent implements OnInit {

  turmas: Turma[] = [];
  disciplinas: Disciplina[] = [];
  carregando = false;
  mensagemErro = '';
  editandoId: number | null = null;

  private readonly turmaService = inject(TurmaService);
  private readonly disciplinaService = inject(DisciplinaService);
  private readonly fb = inject(FormBuilder);

  formulario = this.fb.group({
    codigo: ['', Validators.required],
    semestre: ['', Validators.required],
    capacidadeMaxima: [0, [Validators.required, Validators.min(1)]],
    disciplinaId: [null as number | null, Validators.required]
  });

  ngOnInit(): void {
    this.disciplinaService.listar().subscribe({ next: (dados) => (this.disciplinas = dados) });
    this.carregarLista();
  }

  carregarLista(): void {
    this.carregando = true;
    this.turmaService.listar().subscribe({
      next: (dados) => {
        this.turmas = dados;
        this.carregando = false;
      },
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
        this.carregando = false;
      }
    });
  }

  editar(turma: Turma): void {
    this.editandoId = turma.id ?? null;
    this.formulario.setValue({
      codigo: turma.codigo,
      semestre: turma.semestre,
      capacidadeMaxima: turma.capacidadeMaxima,
      disciplinaId: turma.disciplinaId
    });
  }

  cancelarEdicao(): void {
    this.editandoId = null;
    this.formulario.reset({ capacidadeMaxima: 0, disciplinaId: null });
  }

  salvar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.mensagemErro = '';
    const dados = this.formulario.getRawValue() as Turma;

    const operacao = this.editandoId
      ? this.turmaService.atualizar(this.editandoId, dados)
      : this.turmaService.cadastrar(dados);

    operacao.subscribe({
      next: () => {
        this.cancelarEdicao();
        this.carregarLista();
      },
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
      }
    });
  }

  encerrar(turma: Turma): void {
    if (!turma.id || !confirm(`Encerrar a turma ${turma.codigo} para novas matrículas?`)) {
      return;
    }
    this.turmaService.encerrar(turma.id).subscribe({
      next: () => this.carregarLista(),
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
      }
    });
  }

  excluir(turma: Turma): void {
    if (!turma.id || !confirm(`Deseja realmente excluir a turma ${turma.codigo}?`)) {
      return;
    }
    this.turmaService.excluir(turma.id).subscribe({
      next: () => this.carregarLista(),
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
      }
    });
  }
}


