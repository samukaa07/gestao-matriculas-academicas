package br.com.gestaomatriculasacademicas.controller;

import br.com.gestaomatriculasacademicas.dto.DisciplinaRequisicaoDTO;
import br.com.gestaomatriculasacademicas.dto.DisciplinaRespostaDTO;
import br.com.gestaomatriculasacademicas.service.DisciplinaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disciplinas")
@RequiredArgsConstructor
@Tag(name = "Disciplinas", description = "Cadastro e gestao de disciplinas")
public class DisciplinaController {

    private final DisciplinaService disciplinaService;

    @PostMapping
    public ResponseEntity<DisciplinaRespostaDTO> cadastrar(@Valid @RequestBody DisciplinaRequisicaoDTO dto) {
        DisciplinaRespostaDTO resposta = DisciplinaRespostaDTO.deEntidade(disciplinaService.cadastrar(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping
    public ResponseEntity<List<DisciplinaRespostaDTO>> listar() {
        List<DisciplinaRespostaDTO> resposta = disciplinaService.listarTodas().stream()
                .map(DisciplinaRespostaDTO::deEntidade)
                .toList();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DisciplinaRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(DisciplinaRespostaDTO.deEntidade(disciplinaService.buscarPorId(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DisciplinaRespostaDTO> atualizar(@PathVariable Long id, @Valid @RequestBody DisciplinaRequisicaoDTO dto) {
        return ResponseEntity.ok(DisciplinaRespostaDTO.deEntidade(disciplinaService.atualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        disciplinaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

