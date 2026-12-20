package br.edu.pos.kratos.planos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PlanoRequestDTO(
        @NotBlank(message = "O nome do plano é obrigatório")
        @Size(max = 80, message = "Use no máximo 80 caracteres")
        String nome,

        @NotNull(message = "O valor mensal é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor mensal deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Use no máximo 8 dígitos inteiros e 2 decimais")
        BigDecimal valorMensal,

        @NotNull(message = "A duração em meses é obrigatória")
        @Min(value = 1, message = "A duração mínima é de 1 mês")
        Integer duracaoMeses,

        @NotNull(message = "Informe se o plano está ativo")
        Boolean ativo
) {
}
