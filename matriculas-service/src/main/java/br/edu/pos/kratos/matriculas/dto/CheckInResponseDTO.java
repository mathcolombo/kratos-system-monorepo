package br.edu.pos.kratos.matriculas.dto;

import br.edu.pos.kratos.matriculas.model.CheckIn;

import java.time.LocalDateTime;

public record CheckInResponseDTO(
        Long id,
        Long matriculaId,
        String codigoAluno,
        LocalDateTime dataHora
) {
    public static CheckInResponseDTO fromEntity(CheckIn checkIn) {
        return new CheckInResponseDTO(
                checkIn.getId(),
                checkIn.getMatricula().getId(),
                checkIn.getMatricula().getCodigoAluno(),
                checkIn.getDataHora()
        );
    }
}
