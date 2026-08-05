package br.com.gestaomatriculasacademicas.controller;

import br.com.gestaomatriculasacademicas.dto.AlunoRequisicaoDTO;
import br.com.gestaomatriculasacademicas.dto.AlunoRespostaDTO;
import br.com.gestaomatriculasacademicas.service.AlunoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alunos")
@RequiredArgsConstructor
@Tag(name = "Alunos", description = "Cadastro e gestao de alunos")
public class AlunoController {

    private final AlunoService alunoService;

    @PostMapping
    public ResponseEntity<AlunoRespostaDTO> cadastrar(@Valid @RequestBody AlunoRequisicaoDTO dto) {
        AlunoRespostaDTO resposta = AlunoRespostaDTO.deEntidade(alunoService.cadastrar(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping
    public ResponseEntity<List<AlunoRespostaDTO>> listar() {
        List<AlunoRespostaDTO> resposta = alunoService.listarTodos().stream()
                .map(AlunoRespostaDTO::deEntidade)
                .toList();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlunoRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(AlunoRespostaDTO.deEntidade(alunoService.buscarPorId(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlunoRespostaDTO> atualizar(@PathVariable Long id, @Valid @RequestBody AlunoRequisicaoDTO dto) {
        return ResponseEntity.ok(AlunoRespostaDTO.deEntidade(alunoService.atualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        alunoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

