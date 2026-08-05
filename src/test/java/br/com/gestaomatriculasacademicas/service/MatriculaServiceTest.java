package br.com.gestaomatriculasacademicas.service;

import br.com.gestaomatriculasacademicas.exception.RecursoNaoEncontradoException;
import br.com.gestaomatriculasacademicas.exception.RegraNegocioException;
import br.com.gestaomatriculasacademicas.model.*;
import br.com.gestaomatriculasacademicas.repository.AlunoRepository;
import br.com.gestaomatriculasacademicas.repository.MatriculaRepository;
import br.com.gestaomatriculasacademicas.repository.TurmaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Testes das regras criticas de matricula: turma fechada, limite de vagas,
 * matricula duplicada, confirmacao e cancelamento.
 */
@ExtendWith(MockitoExtension.class)
class MatriculaServiceTest {

    @Mock
    private MatriculaRepository matriculaRepository;

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private TurmaRepository turmaRepository;

    @InjectMocks
    private MatriculaService matriculaService;

    private Aluno aluno;
    private Turma turma;

    @BeforeEach
    void preparar() {
        Curso curso = Curso.builder().id(1L).nome("Sistemas de Informacao").codigo("SI").cargaHoraria(3000).build();
        Disciplina disciplina = Disciplina.builder().id(1L).nome("Banco de Dados").codigo("BD1").cargaHoraria(60).curso(curso).build();

        aluno = Aluno.builder().id(1L).nome("Joao").email("joao@teste.com").cpf("11111111111").build();
        turma = Turma.builder().id(1L).codigo("BD1-2026A").semestre("2026.1")
                .capacidadeMaxima(2).vagasOcupadas(0).status(StatusTurma.ABERTA).disciplina(disciplina).build();
    }

    @Test
    void naoDeveMatricularQuandoTurmaNaoEstaAberta() {
        turma.setStatus(StatusTurma.ENCERRADA);
        when(alunoRepository.findById(1L)).thenReturn(Optional.of(aluno));
        when(turmaRepository.findById(1L)).thenReturn(Optional.of(turma));

        assertThatThrownBy(() -> matriculaService.matricular(1L, 1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("aberta");

        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void naoDeveMatricularDuasVezesNaMesmaTurma() {
        when(alunoRepository.findById(1L)).thenReturn(Optional.of(aluno));
        when(turmaRepository.findById(1L)).thenReturn(Optional.of(turma));
        when(matriculaRepository.findByAlunoIdAndTurmaIdAndStatusNot(1L, 1L, StatusMatricula.CANCELADA))
                .thenReturn(Optional.of(Matricula.builder().id(99L).status(StatusMatricula.PENDENTE).build()));

        assertThatThrownBy(() -> matriculaService.matricular(1L, 1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já possui uma matrícula ativa");

        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void deveCriarMatriculaPendenteQuandoTudoEstaOk() {
        when(alunoRepository.findById(1L)).thenReturn(Optional.of(aluno));
        when(turmaRepository.findById(1L)).thenReturn(Optional.of(turma));
        when(matriculaRepository.findByAlunoIdAndTurmaIdAndStatusNot(1L, 1L, StatusMatricula.CANCELADA))
                .thenReturn(Optional.empty());
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Matricula matricula = matriculaService.matricular(1L, 1L);

        assertThat(matricula.getStatus()).isEqualTo(StatusMatricula.PENDENTE);
        assertThat(matricula.getAluno()).isEqualTo(aluno);
        assertThat(matricula.getTurma()).isEqualTo(turma);
    }

    @Test
    void naoDeveConfirmarQuandoNaoHaVagasDisponiveis() {
        turma.setVagasOcupadas(2); // capacidade maxima e 2, ou seja, lotada
        Matricula matricula = Matricula.builder().id(1L).aluno(aluno).turma(turma).status(StatusMatricula.PENDENTE).build();

        when(matriculaRepository.buscarComAlunoETurma(1L)).thenReturn(Optional.of(matricula));
        when(turmaRepository.buscarComBloqueioParaAtualizacao(1L)).thenReturn(Optional.of(turma));

        assertThatThrownBy(() -> matriculaService.confirmar(1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("não há vagas");

        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void deveConfirmarEConsumirVagaDaTurma() {
        Matricula matricula = Matricula.builder().id(1L).aluno(aluno).turma(turma).status(StatusMatricula.PENDENTE).build();

        when(matriculaRepository.buscarComAlunoETurma(1L)).thenReturn(Optional.of(matricula));
        when(turmaRepository.buscarComBloqueioParaAtualizacao(1L)).thenReturn(Optional.of(turma));
        when(turmaRepository.save(any(Turma.class))).thenAnswer(chamada -> chamada.getArgument(0));
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Matricula confirmada = matriculaService.confirmar(1L);

        assertThat(confirmada.getStatus()).isEqualTo(StatusMatricula.CONFIRMADA);
        assertThat(turma.getVagasOcupadas()).isEqualTo(1);
        verify(turmaRepository).save(turma);
    }

    @Test
    void naoDeveConfirmarMatriculaQueNaoEstaPendente() {
        Matricula matricula = Matricula.builder().id(1L).aluno(aluno).turma(turma).status(StatusMatricula.CONFIRMADA).build();
        when(matriculaRepository.buscarComAlunoETurma(1L)).thenReturn(Optional.of(matricula));

        assertThatThrownBy(() -> matriculaService.confirmar(1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("pendentes");
    }

    @Test
    void deveLiberarVagaAoCancelarMatriculaConfirmada() {
        turma.setVagasOcupadas(1);
        Matricula matricula = Matricula.builder().id(1L).aluno(aluno).turma(turma).status(StatusMatricula.CONFIRMADA).build();

        when(matriculaRepository.buscarComAlunoETurma(1L)).thenReturn(Optional.of(matricula));
        when(turmaRepository.buscarComBloqueioParaAtualizacao(1L)).thenReturn(Optional.of(turma));
        when(turmaRepository.save(any(Turma.class))).thenAnswer(chamada -> chamada.getArgument(0));
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Matricula cancelada = matriculaService.cancelar(1L);

        assertThat(cancelada.getStatus()).isEqualTo(StatusMatricula.CANCELADA);
        assertThat(turma.getVagasOcupadas()).isZero();
    }

    @Test
    void naoDeveLiberarVagaAoCancelarMatriculaPendente() {
        turma.setVagasOcupadas(0);
        Matricula matricula = Matricula.builder().id(1L).aluno(aluno).turma(turma).status(StatusMatricula.PENDENTE).build();

        when(matriculaRepository.buscarComAlunoETurma(1L)).thenReturn(Optional.of(matricula));
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(chamada -> chamada.getArgument(0));

        matriculaService.cancelar(1L);

        verify(turmaRepository, never()).buscarComBloqueioParaAtualizacao(anyLong());
    }

    @Test
    void naoDeveCancelarMatriculaJaCancelada() {
        Matricula matricula = Matricula.builder().id(1L).aluno(aluno).turma(turma).status(StatusMatricula.CANCELADA).build();
        when(matriculaRepository.buscarComAlunoETurma(1L)).thenReturn(Optional.of(matricula));

        assertThatThrownBy(() -> matriculaService.cancelar(1L))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void deveLancarExcecaoQuandoMatriculaNaoExiste() {
        when(matriculaRepository.buscarComAlunoETurma(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matriculaService.buscarPorId(404L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}


