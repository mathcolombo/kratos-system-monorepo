package br.edu.pos.kratos.matriculas.dto;

import br.edu.pos.kratos.matriculas.model.Matricula;
import br.edu.pos.kratos.matriculas.model.StatusMatricula;

import java.time.LocalDate;

public record MatriculaResponseDTO(
        Long id,
        String codigoAluno,
        Long planoId,
        String nomePlano,
        Long modalidadeId,
        String nomeModalidade,
        LocalDate dataInicio,
        LocalDate dataFim,
        StatusMatricula status,
        boolean foraDoPrazo
) {
    public static MatriculaResponseDTO fromEntity(Matricula matricula) {
        return new MatriculaResponseDTO(
                matricula.getId(),
                matricula.getCodigoAluno(),
                matricula.getPlanoId(),
                matricula.getNomePlano(),
                matricula.getModalidadeId(),
                matricula.getNomeModalidade(),
                matricula.getDataInicio(),
                matricula.getDataFim(),
                matricula.getStatus(),
                matricula.estaForaDoPrazo(LocalDate.now())
        );
    }
}
