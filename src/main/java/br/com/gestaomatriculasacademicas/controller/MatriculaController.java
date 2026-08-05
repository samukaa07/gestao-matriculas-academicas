package br.com.gestaomatriculasacademicas.controller;

import br.com.gestaomatriculasacademicas.dto.MatriculaRequisicaoDTO;
import br.com.gestaomatriculasacademicas.dto.MatriculaRespostaDTO;
import br.com.gestaomatriculasacademicas.service.MatriculaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
@RequiredArgsConstructor
@Tag(name = "Matriculas", description = "Fluxo de matricula de alunos em turmas")
public class MatriculaController {

    private final MatriculaService matriculaService;

    @PostMapping
    public ResponseEntity<MatriculaRespostaDTO> matricular(@Valid @RequestBody MatriculaRequisicaoDTO dto) {
        var matricula = matriculaService.matricular(dto.alunoId(), dto.turmaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(MatriculaRespostaDTO.deEntidade(matricula));
    }

    @GetMapping
    public ResponseEntity<List<MatriculaRespostaDTO>> listar() {
        List<MatriculaRespostaDTO> resposta = matriculaService.listarTodas().stream()
                .map(MatriculaRespostaDTO::deEntidade)
                .toList();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatriculaRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(MatriculaRespostaDTO.deEntidade(matriculaService.buscarPorId(id)));
    }

    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<MatriculaRespostaDTO>> listarPorAluno(@PathVariable Long alunoId) {
        List<MatriculaRespostaDTO> resposta = matriculaService.listarPorAluno(alunoId).stream()
                .map(MatriculaRespostaDTO::deEntidade)
                .toList();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/turma/{turmaId}")
    public ResponseEntity<List<MatriculaRespostaDTO>> listarPorTurma(@PathVariable Long turmaId) {
        List<MatriculaRespostaDTO> resposta = matriculaService.listarPorTurma(turmaId).stream()
                .map(MatriculaRespostaDTO::deEntidade)
                .toList();
        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/{id}/confirmar")
    public ResponseEntity<MatriculaRespostaDTO> confirmar(@PathVariable Long id) {
        return ResponseEntity.ok(MatriculaRespostaDTO.deEntidade(matriculaService.confirmar(id)));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<MatriculaRespostaDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(MatriculaRespostaDTO.deEntidade(matriculaService.cancelar(id)));
    }
}

