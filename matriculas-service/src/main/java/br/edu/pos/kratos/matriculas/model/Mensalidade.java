package br.edu.pos.kratos.matriculas.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "mensalidades")
public class Mensalidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "matricula_id", nullable = false)
    private Matricula matricula;

    @Column(nullable = false)
    private Integer numeroParcela;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDate dataVencimento;

    private LocalDate dataPagamento;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private StatusMensalidade status;

    protected Mensalidade() {
    }

    public Mensalidade(Matricula matricula, Integer numeroParcela, BigDecimal valor, LocalDate dataVencimento) {
        this.matricula = matricula;
        this.numeroParcela = numeroParcela;
        this.valor = valor;
        this.dataVencimento = dataVencimento;
        this.status = StatusMensalidade.PENDENTE;
    }

    public boolean estaVencida(LocalDate hoje) {
        return status == StatusMensalidade.PENDENTE && dataVencimento.isBefore(hoje);
    }

    public void pagar(LocalDate data) {
        this.status = StatusMensalidade.PAGA;
        this.dataPagamento = data;
    }

    public void cancelarSePendente() {
        if (status == StatusMensalidade.PENDENTE) {
            this.status = StatusMensalidade.CANCELADA;
        }
    }

    public Long getId() { return id; }
    public Matricula getMatricula() { return matricula; }
    public Integer getNumeroParcela() { return numeroParcela; }
    public BigDecimal getValor() { return valor; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public StatusMensalidade getStatus() { return status; }
}
