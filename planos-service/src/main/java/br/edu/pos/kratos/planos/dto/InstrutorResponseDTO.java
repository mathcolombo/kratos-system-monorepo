package br.edu.pos.kratos.planos.dto;

import br.edu.pos.kratos.planos.model.Instrutor;

public record InstrutorResponseDTO(
        Long id,
        String nome,
        String cref,
        String especialidade
) {
    public static InstrutorResponseDTO fromEntity(Instrutor instrutor) {
        return new InstrutorResponseDTO(
                instrutor.getId(),
                instrutor.getNome(),
                instrutor.getCref(),
                instrutor.getEspecialidade()
        );
    }
}
