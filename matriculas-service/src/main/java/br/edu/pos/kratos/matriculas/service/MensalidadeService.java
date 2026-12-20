package br.edu.pos.kratos.matriculas.service;

import br.edu.pos.kratos.matriculas.dto.MensalidadeResponseDTO;
import br.edu.pos.kratos.matriculas.exception.RecursoNaoEncontradoException;
import br.edu.pos.kratos.matriculas.exception.RegraNegocioException;
import br.edu.pos.kratos.matriculas.model.Mensalidade;
import br.edu.pos.kratos.matriculas.model.StatusMensalidade;
import br.edu.pos.kratos.matriculas.repository.MatriculaRepository;
import br.edu.pos.kratos.matriculas.repository.MensalidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MensalidadeService {

    private final MensalidadeRepository mensalidadeRepository;
    private final MatriculaRepository matriculaRepository;

    public MensalidadeService(MensalidadeRepository mensalidadeRepository, MatriculaRepository matriculaRepository) {
        this.mensalidadeRepository = mensalidadeRepository;
        this.matriculaRepository = matriculaRepository;
    }

    @Transactional(readOnly = true)
    public List<MensalidadeResponseDTO> listarPorMatricula(Long matriculaId) {
        matriculaRepository.obter(matriculaId);
        return mensalidadeRepository.findByMatriculaIdOrderByNumeroParcela(matriculaId).stream()
                .map(MensalidadeResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public MensalidadeResponseDTO pagar(Long matriculaId, Long mensalidadeId) {
        // Bloqueia a matrícula, para o pagamento não cruzar com um cancelamento
        matriculaRepository.obterParaAlterar(matriculaId);
        Mensalidade mensalidade = mensalidadeRepository.findByIdAndMatriculaId(mensalidadeId, matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Mensalidade " + mensalidadeId + " não encontrada na matrícula " + matriculaId));
        if (mensalidade.getStatus() != StatusMensalidade.PENDENTE) {
            throw new RegraNegocioException("A mensalidade " + mensalidadeId + " não está pendente. Situação: "
                    + mensalidade.getStatus() + ".");
        }
        mensalidade.pagar(LocalDate.now());
        return MensalidadeResponseDTO.fromEntity(mensalidade);
    }
}
