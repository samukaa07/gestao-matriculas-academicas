package br.com.gestaomatriculasacademicas.service;

import br.com.gestaomatriculasacademicas.dto.TurmaRequisicaoDTO;
import br.com.gestaomatriculasacademicas.exception.RecursoNaoEncontradoException;
import br.com.gestaomatriculasacademicas.exception.RegraNegocioException;
import br.com.gestaomatriculasacademicas.model.Disciplina;
import br.com.gestaomatriculasacademicas.model.Turma;
import br.com.gestaomatriculasacademicas.repository.TurmaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TurmaService {

    private final TurmaRepository turmaRepository;
    private final DisciplinaService disciplinaService;

    public Turma cadastrar(TurmaRequisicaoDTO dto) {
        if (turmaRepository.existsByCodigo(dto.codigo())) {
            throw new RegraNegocioException("ja existe uma turma cadastrada com este codigo");
        }

        Disciplina disciplina = disciplinaService.buscarPorId(dto.disciplinaId());

        Turma turma = Turma.builder()
                .codigo(dto.codigo())
                .semestre(dto.semestre())
                .capacidadeMaxima(dto.capacidadeMaxima())
                .disciplina(disciplina)
                .build();

        return turmaRepository.save(turma);
    }

    @Transactional(readOnly = true)
    public List<Turma> listarTodas() {
        return turmaRepository.buscarTodasComDisciplina();
    }

    @Transactional(readOnly = true)
    public Turma buscarPorId(Long id) {
        return turmaRepository.buscarComDisciplina(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("turma não encontrada com o id " + id));
    }

    public Turma atualizar(Long id, TurmaRequisicaoDTO dto) {
        Turma turma = buscarPorId(id);

        if (dto.capacidadeMaxima() < turma.getVagasOcupadas()) {
            throw new RegraNegocioException("a nova capacidade não pode ser menor que o número de vagas já ocupadas");
        }

        Disciplina disciplina = disciplinaService.buscarPorId(dto.disciplinaId());

        turma.setCodigo(dto.codigo());
        turma.setSemestre(dto.semestre());
        turma.setCapacidadeMaxima(dto.capacidadeMaxima());
        turma.setDisciplina(disciplina);

        return turmaRepository.save(turma);
    }

    public void excluir(Long id) {
        Turma turma = buscarPorId(id);
        turmaRepository.delete(turma);
    }

    public Turma encerrar(Long id) {
        Turma turma = buscarPorId(id);
        turma.setStatus(br.com.gestaomatriculasacademicas.model.StatusTurma.ENCERRADA);
        return turmaRepository.save(turma);
    }
}


