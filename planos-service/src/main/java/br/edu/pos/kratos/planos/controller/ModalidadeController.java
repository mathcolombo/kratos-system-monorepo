package br.edu.pos.kratos.planos.controller;

import br.edu.pos.kratos.planos.dto.ModalidadeRequestDTO;
import br.edu.pos.kratos.planos.dto.ModalidadeResponseDTO;
import br.edu.pos.kratos.planos.service.ModalidadeService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/modalidades")
public class ModalidadeController {

    private final ModalidadeService service;

    public ModalidadeController(ModalidadeService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ModalidadeResponseDTO>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ModalidadeResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ModalidadeResponseDTO> criar(@Valid @RequestBody ModalidadeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ModalidadeResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ModalidadeRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @Operation(summary = "Uso interno do matriculas-service", description = "Bloqueada no gateway")
    @PatchMapping("/{id}/reservar-vaga")
    public ResponseEntity<ModalidadeResponseDTO> reservarVaga(@PathVariable Long id) {
        return ResponseEntity.ok(service.reservarVaga(id));
    }

    @Operation(summary = "Uso interno do matriculas-service", description = "Bloqueada no gateway")
    @PatchMapping("/{id}/liberar-vaga")
    public ResponseEntity<ModalidadeResponseDTO> liberarVaga(@PathVariable Long id) {
        return ResponseEntity.ok(service.liberarVaga(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
