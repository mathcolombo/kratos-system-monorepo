package br.edu.pos.kratos.planos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ModalidadeRequestDTO(
        @NotBlank(message = "O nome da modalidade é obrigatório")
        @Size(max = 80, message = "Use no máximo 80 caracteres")
        String nome,

        @NotNull(message = "O limite de vagas é obrigatório")
        @Min(value = 1, message = "O limite mínimo é de 1 vaga")
        Integer limiteVagas,

        @NotNull(message = "O ID do instrutor é obrigatório")
        Long instrutorId
) {
}
