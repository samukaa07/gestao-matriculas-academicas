package br.com.gestaomatriculasacademicas.controller;

import br.com.gestaomatriculasacademicas.dto.TurmaRequisicaoDTO;
import br.com.gestaomatriculasacademicas.dto.TurmaRespostaDTO;
import br.com.gestaomatriculasacademicas.service.TurmaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/turmas")
@RequiredArgsConstructor
@Tag(name = "Turmas", description = "Cadastro e gestao de turmas")
public class TurmaController {

    private final TurmaService turmaService;

    @PostMapping
    public ResponseEntity<TurmaRespostaDTO> cadastrar(@Valid @RequestBody TurmaRequisicaoDTO dto) {
        TurmaRespostaDTO resposta = TurmaRespostaDTO.deEntidade(turmaService.cadastrar(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping
    public ResponseEntity<List<TurmaRespostaDTO>> listar() {
        List<TurmaRespostaDTO> resposta = turmaService.listarTodas().stream()
                .map(TurmaRespostaDTO::deEntidade)
                .toList();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TurmaRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(TurmaRespostaDTO.deEntidade(turmaService.buscarPorId(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TurmaRespostaDTO> atualizar(@PathVariable Long id, @Valid @RequestBody TurmaRequisicaoDTO dto) {
        return ResponseEntity.ok(TurmaRespostaDTO.deEntidade(turmaService.atualizar(id, dto)));
    }

    @PatchMapping("/{id}/encerrar")
    public ResponseEntity<TurmaRespostaDTO> encerrar(@PathVariable Long id) {
        return ResponseEntity.ok(TurmaRespostaDTO.deEntidade(turmaService.encerrar(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        turmaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

