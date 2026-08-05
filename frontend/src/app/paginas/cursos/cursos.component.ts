import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Curso } from '../../modelos/curso';
import { CursoService } from '../../servicos/curso.service';
import { extrairMensagemDeErro } from '../../utilitarios/erro';

@Component({
  selector: 'app-cursos',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './cursos.component.html',
  styleUrl: './cursos.component.scss'
})
export class CursosComponent implements OnInit {

  cursos: Curso[] = [];
  carregando = false;
  mensagemErro = '';
  editandoId: number | null = null;

  private readonly cursoService = inject(CursoService);
  private readonly fb = inject(FormBuilder);

  formulario = this.fb.group({
    nome: ['', Validators.required],
    codigo: ['', Validators.required],
    cargaHoraria: [0, [Validators.required, Validators.min(1)]]
  });

  ngOnInit(): void {
    this.carregarLista();
  }

  carregarLista(): void {
    this.carregando = true;
    this.cursoService.listar().subscribe({
      next: (dados) => {
        this.cursos = dados;
        this.carregando = false;
      },
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
        this.carregando = false;
      }
    });
  }

  editar(curso: Curso): void {
    this.editandoId = curso.id ?? null;
    this.formulario.setValue({
      nome: curso.nome,
      codigo: curso.codigo,
      cargaHoraria: curso.cargaHoraria
    });
  }

  cancelarEdicao(): void {
    this.editandoId = null;
    this.formulario.reset({ cargaHoraria: 0 });
  }

  salvar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.mensagemErro = '';
    const dados = this.formulario.getRawValue() as Curso;

    const operacao = this.editandoId
      ? this.cursoService.atualizar(this.editandoId, dados)
      : this.cursoService.cadastrar(dados);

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

  excluir(curso: Curso): void {
    if (!curso.id || !confirm(`Deseja realmente excluir o curso ${curso.nome}?`)) {
      return;
    }
    this.cursoService.excluir(curso.id).subscribe({
      next: () => this.carregarLista(),
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
      }
    });
  }
}


