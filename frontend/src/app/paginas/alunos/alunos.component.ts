import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Aluno } from '../../modelos/aluno';
import { AlunoService } from '../../servicos/aluno.service';
import { extrairMensagemDeErro } from '../../utilitarios/erro';

@Component({
  selector: 'app-alunos',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './alunos.component.html',
  styleUrl: './alunos.component.scss'
})
export class AlunosComponent implements OnInit {

  alunos: Aluno[] = [];
  carregando = false;
  mensagemErro = '';
  editandoId: number | null = null;

  private readonly alunoService = inject(AlunoService);
  private readonly fb = inject(FormBuilder);

  formulario = this.fb.group({
    nome: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    cpf: ['', Validators.required],
    dataNascimento: ['', Validators.required]
  });

  ngOnInit(): void {
    this.carregarLista();
  }

  carregarLista(): void {
    this.carregando = true;
    this.alunoService.listar().subscribe({
      next: (dados) => {
        this.alunos = dados;
        this.carregando = false;
      },
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
        this.carregando = false;
      }
    });
  }

  editar(aluno: Aluno): void {
    this.editandoId = aluno.id ?? null;
    this.formulario.setValue({
      nome: aluno.nome,
      email: aluno.email,
      cpf: aluno.cpf,
      dataNascimento: aluno.dataNascimento
    });
  }

  cancelarEdicao(): void {
    this.editandoId = null;
    this.formulario.reset();
  }

  salvar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.mensagemErro = '';
    const dados = this.formulario.getRawValue() as Aluno;

    const operacao = this.editandoId
      ? this.alunoService.atualizar(this.editandoId, dados)
      : this.alunoService.cadastrar(dados);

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

  excluir(aluno: Aluno): void {
    if (!aluno.id || !confirm(`Deseja realmente excluir o aluno ${aluno.nome}?`)) {
      return;
    }
    this.alunoService.excluir(aluno.id).subscribe({
      next: () => this.carregarLista(),
      error: (erro: HttpErrorResponse) => {
        this.mensagemErro = extrairMensagemDeErro(erro);
      }
    });
  }
}


