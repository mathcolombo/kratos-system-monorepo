package br.edu.pos.kratos.matriculas.dto;

import java.math.BigDecimal;

public record PlanoResumoDTO(
        Long id,
        String nome,
        BigDecimal valorMensal,
        Integer duracaoMeses,
        Boolean ativo,
        String instanciaOrigem
) {
}
