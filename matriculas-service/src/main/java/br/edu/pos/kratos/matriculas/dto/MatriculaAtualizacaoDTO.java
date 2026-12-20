package br.edu.pos.kratos.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// O plano não entra aqui: as mensalidades já foram geradas com o valor dele
public record MatriculaAtualizacaoDTO(
        @NotBlank(message = "O código do aluno é obrigatório")
        @Size(max = 50, message = "Use no máximo 50 caracteres")
        String codigoAluno,

        @NotNull(message = "O ID da modalidade é obrigatório")
        Long modalidadeId
) {
}
