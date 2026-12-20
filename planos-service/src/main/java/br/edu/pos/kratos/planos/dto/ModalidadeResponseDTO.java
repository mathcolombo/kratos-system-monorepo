package br.edu.pos.kratos.planos.dto;

import br.edu.pos.kratos.planos.model.Modalidade;

public record ModalidadeResponseDTO(
        Long id,
        String nome,
        Integer limiteVagas,
        Integer vagasOcupadas,
        Integer vagasDisponiveis,
        Long instrutorId,
        String nomeInstrutor,
        String instanciaOrigem
) {
    public static ModalidadeResponseDTO fromEntity(Modalidade modalidade, String instanciaOrigem) {
        return new ModalidadeResponseDTO(
                modalidade.getId(),
                modalidade.getNome(),
                modalidade.getLimiteVagas(),
                modalidade.getVagasOcupadas(),
                modalidade.getVagasDisponiveis(),
                modalidade.getInstrutor().getId(),
                modalidade.getInstrutor().getNome(),
                instanciaOrigem
        );
    }
}
