package com.example.servicos.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "empreitas")
public class Atividade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cliente;

    @Column(nullable = false)
    private String endereco;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "data_servico", nullable = false)
    private LocalDate data;

    @Column(name = "hora_servico", nullable = false)
    private LocalTime hora;

    @Column(name = "status_atividade", nullable = false)
    private String statusAtividade = "PENDENTE";

    @Column(name = "criado_em", insertable = false, updatable = false)
    private LocalDateTime criadoEm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    protected Atividade() {
    }

    public Atividade(String cliente, String endereco, BigDecimal valor, String descricao, LocalDate data, LocalTime hora,
            Usuario usuario) {
        this.cliente = cliente;
        this.endereco = endereco;
        this.valor = valor;
        this.descricao = descricao;
        this.data = data;
        this.hora = hora;
        this.usuario = usuario;
    }

    public Long getId() {
        return id;
    }

    public String getCliente() {
        return cliente;
    }

    public String getEndereco() {
        return endereco;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHora() {
        return hora;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getStatusAtividade() {
        return statusAtividade;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
