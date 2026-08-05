package br.com.gestaomatriculasacademicas.service;

import br.com.gestaomatriculasacademicas.dto.AlunoRequisicaoDTO;
import br.com.gestaomatriculasacademicas.exception.RecursoNaoEncontradoException;
import br.com.gestaomatriculasacademicas.exception.RegraNegocioException;
import br.com.gestaomatriculasacademicas.model.Aluno;
import br.com.gestaomatriculasacademicas.repository.AlunoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AlunoService {

    private final AlunoRepository alunoRepository;

    public Aluno cadastrar(AlunoRequisicaoDTO dto) {
        if (alunoRepository.existsByEmail(dto.email())) {
            throw new RegraNegocioException("ja existe um aluno cadastrado com este email");
        }
        if (alunoRepository.existsByCpf(dto.cpf())) {
            throw new RegraNegocioException("ja existe um aluno cadastrado com este cpf");
        }

        Aluno aluno = Aluno.builder()
                .nome(dto.nome())
                .email(dto.email())
                .cpf(dto.cpf())
                .dataNascimento(dto.dataNascimento())
                .ativo(true)
                .build();

        return alunoRepository.save(aluno);
    }

    @Transactional(readOnly = true)
    public List<Aluno> listarTodos() {
        return alunoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Aluno buscarPorId(Long id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("aluno não encontrado com o id " + id));
    }

    public Aluno atualizar(Long id, AlunoRequisicaoDTO dto) {
        Aluno aluno = buscarPorId(id);

        alunoRepository.findByEmail(dto.email())
                .filter(outro -> !outro.getId().equals(id))
                .ifPresent(outro -> {
                    throw new RegraNegocioException("já existe um aluno cadastrado com este email");
                });

        aluno.setNome(dto.nome());
        aluno.setEmail(dto.email());
        aluno.setCpf(dto.cpf());
        aluno.setDataNascimento(dto.dataNascimento());

        return alunoRepository.save(aluno);
    }

    public void excluir(Long id) {
        Aluno aluno = buscarPorId(id);
        alunoRepository.delete(aluno);
    }
}

