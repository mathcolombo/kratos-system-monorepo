package br.edu.pos.kratos.matriculas.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Entity
@Table(name = "matriculas")
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String codigoAluno;

    // Referências ao planos-service: só o ID e uma cópia do nome, sem chave estrangeira
    @Column(nullable = false)
    private Long planoId;

    @Column(nullable = false, length = 80)
    private String nomePlano;

    @Column(nullable = false)
    private Long modalidadeId;

    @Column(nullable = false, length = 80)
    private String nomeModalidade;

    @Column(nullable = false)
    private LocalDate dataInicio;

    @Column(nullable = false)
    private LocalDate dataFim;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private StatusMatricula status;

    protected Matricula() {
    }

    public Matricula(String codigoAluno, Long planoId, String nomePlano, Long modalidadeId, String nomeModalidade,
                     LocalDate dataInicio, LocalDate dataFim) {
        this.codigoAluno = codigoAluno;
        this.planoId = planoId;
        this.nomePlano = nomePlano;
        this.modalidadeId = modalidadeId;
        this.nomeModalidade = nomeModalidade;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.status = StatusMatricula.ATIVA;
    }

    public boolean estaCancelada() {
        return status == StatusMatricula.CANCELADA;
    }

    // O último dia do plano ainda vale
    public boolean estaForaDoPrazo(LocalDate hoje) {
        return hoje.isAfter(dataFim);
    }

    public void trocarModalidade(Long modalidadeId, String nomeModalidade) {
        this.modalidadeId = modalidadeId;
        this.nomeModalidade = nomeModalidade;
    }

    public void renovar(String nomePlano, LocalDate novaDataFim) {
        this.nomePlano = nomePlano;
        this.dataFim = novaDataFim;
    }

    public void cancelar() {
        this.status = StatusMatricula.CANCELADA;
    }

    public Long getId() { return id; }
    public String getCodigoAluno() { return codigoAluno; }
    public void setCodigoAluno(String codigoAluno) { this.codigoAluno = codigoAluno; }
    public Long getPlanoId() { return planoId; }
    public String getNomePlano() { return nomePlano; }
    public Long getModalidadeId() { return modalidadeId; }
    public String getNomeModalidade() { return nomeModalidade; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public StatusMatricula getStatus() { return status; }
}
