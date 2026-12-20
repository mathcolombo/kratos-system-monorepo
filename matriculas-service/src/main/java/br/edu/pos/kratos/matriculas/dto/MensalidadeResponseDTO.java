package br.edu.pos.kratos.matriculas.dto;

import br.edu.pos.kratos.matriculas.model.Mensalidade;
import br.edu.pos.kratos.matriculas.model.StatusMensalidade;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MensalidadeResponseDTO(
        Long id,
        Long matriculaId,
        Integer numeroParcela,
        BigDecimal valor,
        LocalDate dataVencimento,
        LocalDate dataPagamento,
        StatusMensalidade status,
        boolean vencida
) {
    public static MensalidadeResponseDTO fromEntity(Mensalidade mensalidade) {
        return new MensalidadeResponseDTO(
                mensalidade.getId(),
                mensalidade.getMatricula().getId(),
                mensalidade.getNumeroParcela(),
                mensalidade.getValor(),
                mensalidade.getDataVencimento(),
                mensalidade.getDataPagamento(),
                mensalidade.getStatus(),
                mensalidade.estaVencida(LocalDate.now())
        );
    }
}
