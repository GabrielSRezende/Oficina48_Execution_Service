package br.com.oficina48.infrastructure.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "insumos")
public class InsumoEntity {

    @Id
    private String id;
    private String nome;
    private String unidade;
    private BigDecimal precoUnitario;
    private BigDecimal quantidadeEstoque;
    private LocalDateTime deletedAt;

    protected InsumoEntity(String id, String nome, String unidade, BigDecimal precoUnitario, BigDecimal quantidadeEstoque) {
        this.id = id;
        this.nome = nome;
        this.unidade = unidade;
        this.precoUnitario = precoUnitario;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public InsumoEntity(String nome, String unidade, BigDecimal precoUnitario, BigDecimal quantidadeEstoque) {
        this.nome = nome;
        this.unidade = unidade;
        this.precoUnitario = precoUnitario;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public InsumoEntity() {

    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getUnidade() {
        return unidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public BigDecimal getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public void setQuantidadeEstoque(BigDecimal quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}