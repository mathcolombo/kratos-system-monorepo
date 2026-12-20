package br.edu.pos.kratos.planos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InstrutorRequestDTO(
        @NotBlank(message = "O nome do instrutor é obrigatório")
        @Size(max = 120, message = "Use no máximo 120 caracteres")
        String nome,

        @NotBlank(message = "O CREF é obrigatório")
        @Size(max = 20, message = "Use no máximo 20 caracteres")
        String cref,

        @NotBlank(message = "A especialidade é obrigatória")
        @Size(max = 80, message = "Use no máximo 80 caracteres")
        String especialidade
) {
}
