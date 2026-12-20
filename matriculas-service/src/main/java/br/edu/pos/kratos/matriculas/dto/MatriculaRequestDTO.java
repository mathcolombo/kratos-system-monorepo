package br.edu.pos.kratos.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MatriculaRequestDTO(
        @NotBlank(message = "O código do aluno é obrigatório")
        @Size(max = 50, message = "Use no máximo 50 caracteres")
        String codigoAluno,

        @NotNull(message = "O ID do plano é obrigatório")
        Long planoId,

        @NotNull(message = "O ID da modalidade é obrigatório")
        Long modalidadeId
) {
}
