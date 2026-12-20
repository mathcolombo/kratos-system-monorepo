package br.edu.pos.kratos.matriculas.controller;

import br.edu.pos.kratos.matriculas.dto.CheckInResponseDTO;
import br.edu.pos.kratos.matriculas.dto.MatriculaAtualizacaoDTO;
import br.edu.pos.kratos.matriculas.dto.MatriculaRequestDTO;
import br.edu.pos.kratos.matriculas.dto.MatriculaResponseDTO;
import br.edu.pos.kratos.matriculas.dto.MensalidadeResponseDTO;
import br.edu.pos.kratos.matriculas.dto.PlanoResumoDTO;
import br.edu.pos.kratos.matriculas.service.CheckInService;
import br.edu.pos.kratos.matriculas.service.MatriculaService;
import br.edu.pos.kratos.matriculas.service.MensalidadeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final CheckInService checkInService;
    private final MensalidadeService mensalidadeService;

    public MatriculaController(MatriculaService matriculaService,
                               CheckInService checkInService,
                               MensalidadeService mensalidadeService) {
        this.matriculaService = matriculaService;
        this.checkInService = checkInService;
        this.mensalidadeService = mensalidadeService;
    }

    @GetMapping
    public ResponseEntity<List<MatriculaResponseDTO>> listar(@RequestParam(required = false) String codigoAluno) {
        return ResponseEntity.ok(matriculaService.listar(codigoAluno));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatriculaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(matriculaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<MatriculaResponseDTO> matricular(@Valid @RequestBody MatriculaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matriculaService.matricular(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MatriculaResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody MatriculaAtualizacaoDTO dto) {
        return ResponseEntity.ok(matriculaService.atualizar(id, dto));
    }

    // Cancela em vez de apagar, para manter o histórico de mensalidades e check-ins
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        matriculaService.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/renovar")
    public ResponseEntity<MatriculaResponseDTO> renovar(@PathVariable Long id) {
        return ResponseEntity.ok(matriculaService.renovar(id));
    }

    @PostMapping("/{id}/check-ins")
    public ResponseEntity<CheckInResponseDTO> registrarCheckIn(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(checkInService.registrar(id));
    }

    @GetMapping("/{id}/check-ins")
    public ResponseEntity<List<CheckInResponseDTO>> listarCheckIns(@PathVariable Long id) {
        return ResponseEntity.ok(checkInService.listarPorMatricula(id));
    }

    @GetMapping("/{id}/mensalidades")
    public ResponseEntity<List<MensalidadeResponseDTO>> listarMensalidades(@PathVariable Long id) {
        return ResponseEntity.ok(mensalidadeService.listarPorMatricula(id));
    }

    @PatchMapping("/{id}/mensalidades/{mensalidadeId}/pagar")
    public ResponseEntity<MensalidadeResponseDTO> pagarMensalidade(@PathVariable Long id, @PathVariable Long mensalidadeId) {
        return ResponseEntity.ok(mensalidadeService.pagar(id, mensalidadeId));
    }

    // Auxiliar, para observar o balanceamento e o Circuit Breaker
    @GetMapping("/consultar-plano/{planoId}")
    public ResponseEntity<PlanoResumoDTO> consultarPlano(@PathVariable Long planoId) {
        return ResponseEntity.ok(matriculaService.consultarPlano(planoId));
    }
}
