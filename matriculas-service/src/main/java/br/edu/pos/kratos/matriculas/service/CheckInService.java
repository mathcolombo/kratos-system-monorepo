package br.edu.pos.kratos.matriculas.service;

import br.edu.pos.kratos.matriculas.dto.CheckInResponseDTO;
import br.edu.pos.kratos.matriculas.exception.RegraNegocioException;
import br.edu.pos.kratos.matriculas.model.CheckIn;
import br.edu.pos.kratos.matriculas.model.Matricula;
import br.edu.pos.kratos.matriculas.model.StatusMensalidade;
import br.edu.pos.kratos.matriculas.repository.CheckInRepository;
import br.edu.pos.kratos.matriculas.repository.MatriculaRepository;
import br.edu.pos.kratos.matriculas.repository.MensalidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Usa só dados locais: o check-in funciona mesmo com o planos-service fora do ar
@Service
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final MatriculaRepository matriculaRepository;
    private final MensalidadeRepository mensalidadeRepository;

    public CheckInService(CheckInRepository checkInRepository,
                          MatriculaRepository matriculaRepository,
                          MensalidadeRepository mensalidadeRepository) {
        this.checkInRepository = checkInRepository;
        this.matriculaRepository = matriculaRepository;
        this.mensalidadeRepository = mensalidadeRepository;
    }

    @Transactional
    public CheckInResponseDTO registrar(Long matriculaId) {
        LocalDate hoje = LocalDate.now();
        Matricula matricula = matriculaRepository.obter(matriculaId);
        if (matricula.estaCancelada()) {
            throw new RegraNegocioException("A matrícula " + matriculaId + " está cancelada.");
        }
        if (matricula.estaForaDoPrazo(hoje)) {
            throw new RegraNegocioException("A matrícula " + matriculaId + " está fora do prazo. Renove para continuar.");
        }
        if (mensalidadeRepository.existsByMatriculaIdAndStatusAndDataVencimentoBefore(
                matriculaId, StatusMensalidade.PENDENTE, hoje)) {
            throw new RegraNegocioException("A matrícula " + matriculaId + " tem mensalidade vencida.");
        }
        return CheckInResponseDTO.fromEntity(checkInRepository.save(new CheckIn(matricula, LocalDateTime.now())));
    }

    @Transactional(readOnly = true)
    public List<CheckInResponseDTO> listarPorMatricula(Long matriculaId) {
        matriculaRepository.obter(matriculaId);
        return checkInRepository.findByMatriculaIdOrderByDataHoraDesc(matriculaId).stream()
                .map(CheckInResponseDTO::fromEntity)
                .toList();
    }
}
