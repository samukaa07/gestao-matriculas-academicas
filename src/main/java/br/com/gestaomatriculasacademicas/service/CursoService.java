package br.com.gestaomatriculasacademicas.service;

import br.com.gestaomatriculasacademicas.dto.CursoRequisicaoDTO;
import br.com.gestaomatriculasacademicas.exception.RecursoNaoEncontradoException;
import br.com.gestaomatriculasacademicas.exception.RegraNegocioException;
import br.com.gestaomatriculasacademicas.model.Curso;
import br.com.gestaomatriculasacademicas.repository.CursoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CursoService {

    private final CursoRepository cursoRepository;

    public Curso cadastrar(CursoRequisicaoDTO dto) {
        if (cursoRepository.existsByCodigo(dto.codigo())) {
            throw new RegraNegocioException("ja existe um curso cadastrado com este codigo");
        }

        Curso curso = Curso.builder()
                .nome(dto.nome())
                .codigo(dto.codigo())
                .cargaHoraria(dto.cargaHoraria())
                .build();

        return cursoRepository.save(curso);
    }

    @Transactional(readOnly = true)
    public List<Curso> listarTodos() {
        return cursoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Curso buscarPorId(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("curso não encontrado com o id " + id));
    }

    public Curso atualizar(Long id, CursoRequisicaoDTO dto) {
        Curso curso = buscarPorId(id);
        curso.setNome(dto.nome());
        curso.setCodigo(dto.codigo());
        curso.setCargaHoraria(dto.cargaHoraria());
        return cursoRepository.save(curso);
    }

    public void excluir(Long id) {
        Curso curso = buscarPorId(id);
        cursoRepository.delete(curso);
    }
}

