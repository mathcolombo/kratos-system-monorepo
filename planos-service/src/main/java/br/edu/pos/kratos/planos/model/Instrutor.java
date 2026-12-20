package br.edu.pos.kratos.planos.model;

import jakarta.persistence.*;

@Entity
@Table(name = "instrutores")
public class Instrutor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 20)
    private String cref;

    @Column(nullable = false, length = 80)
    private String especialidade;

    public Instrutor() {
    }

    public Instrutor(String nome, String cref, String especialidade) {
        this.nome = nome;
        this.cref = cref;
        this.especialidade = especialidade;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCref() { return cref; }
    public void setCref(String cref) { this.cref = cref; }

    public String getEspecialidade() { return especialidade; }
    public void setEspecialidade(String especialidade) { this.especialidade = especialidade; }
}
