package br.edu.pos.kratos.planos.model;

import jakarta.persistence.*;

@Entity
@Table(name = "modalidades")
public class Modalidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nome;

    @Column(nullable = false)
    private Integer limiteVagas;

    // Só muda por reservarVaga e liberarVaga, no repositório. Com updatable = false,
    // editar a modalidade não sobrescreve uma reserva feita ao mesmo tempo.
    @Column(nullable = false, updatable = false)
    private Integer vagasOcupadas;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instrutor_id", nullable = false)
    private Instrutor instrutor;

    public Modalidade() {
    }

    public Modalidade(String nome, Integer limiteVagas, Instrutor instrutor) {
        this.nome = nome;
        this.limiteVagas = limiteVagas;
        this.vagasOcupadas = 0;
        this.instrutor = instrutor;
    }

    public int getVagasDisponiveis() {
        return limiteVagas - vagasOcupadas;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getLimiteVagas() { return limiteVagas; }
    public void setLimiteVagas(Integer limiteVagas) { this.limiteVagas = limiteVagas; }

    public Integer getVagasOcupadas() { return vagasOcupadas; }

    public Instrutor getInstrutor() { return instrutor; }
    public void setInstrutor(Instrutor instrutor) { this.instrutor = instrutor; }
}
