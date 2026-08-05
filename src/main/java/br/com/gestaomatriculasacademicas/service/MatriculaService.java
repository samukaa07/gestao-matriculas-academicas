package br.com.gestaomatriculasacademicas.service;

import br.com.gestaomatriculasacademicas.exception.RecursoNaoEncontradoException;
import br.com.gestaomatriculasacademicas.exception.RegraNegocioException;
import br.com.gestaomatriculasacademicas.model.*;
import br.com.gestaomatriculasacademicas.repository.AlunoRepository;
import br.com.gestaomatriculasacademicas.repository.MatriculaRepository;
import br.com.gestaomatriculasacademicas.repository.TurmaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Concentra as regras de negocio da matricula academica: abertura de turma,
 * limite de vagas, duplicidade e o ciclo de vida PENDENTE -> CONFIRMADA/CANCELADA.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final TurmaRepository turmaRepository;

    public Matricula matricular(Long alunoId, Long turmaId) {
        Aluno aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("aluno não encontrado com o id " + alunoId));

        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("turma não encontrada com o id " + turmaId));

        if (turma.getStatus() != StatusTurma.ABERTA) {
            throw new RegraNegocioException("a turma não está aberta para matrículas");
        }

        matriculaRepository.findByAlunoIdAndTurmaIdAndStatusNot(alunoId, turmaId, StatusMatricula.CANCELADA)
                .ifPresent(existente -> {
                    throw new RegraNegocioException("o aluno já possui uma matrícula ativa nesta turma");
                });

        Matricula matricula = Matricula.builder()
                .aluno(aluno)
                .turma(turma)
                .status(StatusMatricula.PENDENTE)
                .build();

        return matriculaRepository.save(matricula);
    }

    public Matricula confirmar(Long matriculaId) {
        Matricula matricula = buscarPorId(matriculaId);

        if (matricula.getStatus() != StatusMatricula.PENDENTE) {
            throw new RegraNegocioException("apenas matrículas pendentes podem ser confirmadas");
        }

        // busca a turma com bloqueio para evitar que duas confirmacoes concorrentes
        // estourem o limite de vagas
        Turma turma = turmaRepository.buscarComBloqueioParaAtualizacao(matricula.getTurma().getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("turma não encontrada"));

        if (!turma.temVagaDisponivel()) {
            throw new RegraNegocioException("não há vagas disponíveis nesta turma");
        }

        turma.ocuparVaga();
        turmaRepository.save(turma);

        matricula.setStatus(StatusMatricula.CONFIRMADA);
        matricula.setDataAtualizacao(LocalDateTime.now());
        matriculaRepository.save(matricula);

        return buscarPorId(matriculaId);
    }

    public Matricula cancelar(Long matriculaId) {
        Matricula matricula = buscarPorId(matriculaId);

        if (matricula.getStatus() == StatusMatricula.CANCELADA) {
            throw new RegraNegocioException("esta matrícula já está cancelada");
        }

        if (matricula.getStatus() == StatusMatricula.CONFIRMADA) {
            Turma turma = turmaRepository.buscarComBloqueioParaAtualizacao(matricula.getTurma().getId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("turma não encontrada"));
            turma.liberarVaga();
            turmaRepository.save(turma);
        }

        matricula.setStatus(StatusMatricula.CANCELADA);
        matricula.setDataAtualizacao(LocalDateTime.now());
        matriculaRepository.save(matricula);

        return buscarPorId(matriculaId);
    }

    @Transactional(readOnly = true)
    public Matricula buscarPorId(Long id) {
        return matriculaRepository.buscarComAlunoETurma(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("matrícula não encontrada com o id " + id));
    }

    @Transactional(readOnly = true)
    public List<Matricula> listarTodas() {
        return matriculaRepository.buscarTodasComAlunoETurma();
    }

    @Transactional(readOnly = true)
    public List<Matricula> listarPorAluno(Long alunoId) {
        return matriculaRepository.findByAlunoId(alunoId);
    }

    @Transactional(readOnly = true)
    public List<Matricula> listarPorTurma(Long turmaId) {
        return matriculaRepository.findByTurmaId(turmaId);
    }
}



