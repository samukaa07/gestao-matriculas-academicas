package br.com.gestaomatriculasacademicas.controller;

import br.com.gestaomatriculasacademicas.dto.CursoRequisicaoDTO;
import br.com.gestaomatriculasacademicas.dto.CursoRespostaDTO;
import br.com.gestaomatriculasacademicas.service.CursoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
@Tag(name = "Cursos", description = "Cadastro e gestao de cursos")
public class CursoController {

    private final CursoService cursoService;

    @PostMapping
    public ResponseEntity<CursoRespostaDTO> cadastrar(@Valid @RequestBody CursoRequisicaoDTO dto) {
        CursoRespostaDTO resposta = CursoRespostaDTO.deEntidade(cursoService.cadastrar(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping
    public ResponseEntity<List<CursoRespostaDTO>> listar() {
        List<CursoRespostaDTO> resposta = cursoService.listarTodos().stream()
                .map(CursoRespostaDTO::deEntidade)
                .toList();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CursoRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(CursoRespostaDTO.deEntidade(cursoService.buscarPorId(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CursoRespostaDTO> atualizar(@PathVariable Long id, @Valid @RequestBody CursoRequisicaoDTO dto) {
        return ResponseEntity.ok(CursoRespostaDTO.deEntidade(cursoService.atualizar(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        cursoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

