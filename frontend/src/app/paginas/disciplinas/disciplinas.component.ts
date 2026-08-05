import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Disciplina } from '../../modelos/disciplina';
import { Curso } from '../../modelos/curso';
import { DisciplinaService } from '../../servicos/disciplina.service';
import { CursoService } from '../../servicos/curso.service';
import { extrairMensagemDeErro } from '../../utilitarios/erro';

@Component({
  selector: 'app-disciplinas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './disciplinas.component.html',
  styleUrl: './disciplinas.component.scss'
})
export class DisciplinasComponent implements OnInit {

  disciplinas: Disciplina[] = [];
  cursos: Curso[] = [];
  carregando = false;
  mensagemErro = '';
  editandoId: number | null = null;

  private readonly disciplinaService = inject(DisciplinaService);
  private readonly cursoService = inject(CursoService);
  private readonly fb = inject(FormBuilder);

  formulario = this.fb.group({
    nome: ['', Validators.required],
    codigo: ['', Validators.required],
    cargaHoraria: [0, [Validators.required, Validators.min(1)]],
    cursoId: [null as number | null, Validators.required]
  });

  ngOnInit(): void {
    this.cursoService.listar().subscribe({ next: (dados) => (this.cursos = dados) });
    this.carregarLista();
  }

  carregarLista(): void {
    this.carregando = true;
    this.disciplinaService.listar().subscribe({
      next: (dados) => {
        this.disciplinas = dados;
        this.carregando = false;
      },
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
        this.carregando = false;
      }
    });
  }

  editar(disciplina: Disciplina): void {
    this.editandoId = disciplina.id ?? null;
    this.formulario.setValue({
      nome: disciplina.nome,
      codigo: disciplina.codigo,
      cargaHoraria: disciplina.cargaHoraria,
      cursoId: disciplina.cursoId
    });
  }

  cancelarEdicao(): void {
    this.editandoId = null;
    this.formulario.reset({ cargaHoraria: 0, cursoId: null });
  }

  salvar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.mensagemErro = '';
    const dados = this.formulario.getRawValue() as Disciplina;

    const operacao = this.editandoId
      ? this.disciplinaService.atualizar(this.editandoId, dados)
      : this.disciplinaService.cadastrar(dados);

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

  excluir(disciplina: Disciplina): void {
    if (!disciplina.id || !confirm(`Deseja realmente excluir a disciplina ${disciplina.nome}?`)) {
      return;
    }
    this.disciplinaService.excluir(disciplina.id).subscribe({
      next: () => this.carregarLista(),
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
      }
    });
  }
}


