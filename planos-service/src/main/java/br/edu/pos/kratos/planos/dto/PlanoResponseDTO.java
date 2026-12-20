package br.edu.pos.kratos.planos.dto;

import br.edu.pos.kratos.planos.model.Plano;

import java.math.BigDecimal;

public record PlanoResponseDTO(
        Long id,
        String nome,
        BigDecimal valorMensal,
        Integer duracaoMeses,
        Boolean ativo,
        String instanciaOrigem
) {
    public static PlanoResponseDTO fromEntity(Plano plano, String instanciaOrigem) {
        return new PlanoResponseDTO(
                plano.getId(),
                plano.getNome(),
                plano.getValorMensal(),
                plano.getDuracaoMeses(),
                plano.getAtivo(),
                instanciaOrigem
        );
    }
}
