package br.com.gestaomatriculasacademicas.service;

import br.com.gestaomatriculasacademicas.dto.DisciplinaRequisicaoDTO;
import br.com.gestaomatriculasacademicas.exception.RecursoNaoEncontradoException;
import br.com.gestaomatriculasacademicas.exception.RegraNegocioException;
import br.com.gestaomatriculasacademicas.model.Curso;
import br.com.gestaomatriculasacademicas.model.Disciplina;
import br.com.gestaomatriculasacademicas.repository.DisciplinaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final CursoService cursoService;

    public Disciplina cadastrar(DisciplinaRequisicaoDTO dto) {
        if (disciplinaRepository.existsByCodigo(dto.codigo())) {
            throw new RegraNegocioException("ja existe uma disciplina cadastrada com este codigo");
        }

        Curso curso = cursoService.buscarPorId(dto.cursoId());

        Disciplina disciplina = Disciplina.builder()
                .nome(dto.nome())
                .codigo(dto.codigo())
                .cargaHoraria(dto.cargaHoraria())
                .curso(curso)
                .build();

        return disciplinaRepository.save(disciplina);
    }

    @Transactional(readOnly = true)
    public List<Disciplina> listarTodas() {
        return disciplinaRepository.buscarTodasComCurso();
    }

    @Transactional(readOnly = true)
    public Disciplina buscarPorId(Long id) {
        return disciplinaRepository.buscarComCurso(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("disciplina não encontrada com o id " + id));
    }

    public Disciplina atualizar(Long id, DisciplinaRequisicaoDTO dto) {
        Disciplina disciplina = buscarPorId(id);
        Curso curso = cursoService.buscarPorId(dto.cursoId());

        disciplina.setNome(dto.nome());
        disciplina.setCodigo(dto.codigo());
        disciplina.setCargaHoraria(dto.cargaHoraria());
        disciplina.setCurso(curso);

        return disciplinaRepository.save(disciplina);
    }

    public void excluir(Long id) {
        Disciplina disciplina = buscarPorId(id);
        disciplinaRepository.delete(disciplina);
    }
}


