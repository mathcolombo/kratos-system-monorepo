package br.edu.pos.kratos.matriculas.dto;

public record ModalidadeResumoDTO(
        Long id,
        String nome,
        Integer vagasDisponiveis,
        String instanciaOrigem
) {
}
