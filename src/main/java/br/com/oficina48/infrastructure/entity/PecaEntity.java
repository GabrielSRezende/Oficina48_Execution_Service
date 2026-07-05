package br.com.oficina48.infrastructure.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pecas")
public class PecaEntity {

    @Id
    private String id;
    private String nome;
    private String codigoFabricante;
    private BigDecimal preco;
    private Integer quantidadeEstoque;
    private LocalDateTime deletedAt;

    protected PecaEntity(String id, String nome, String codigoFabricante, BigDecimal preco, int quantidadeEstoque) {
        this.id = id;
        this.nome = nome;
        this.codigoFabricante = codigoFabricante;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public PecaEntity(String nome, String codigoFabricante, BigDecimal preco, int quantidadeEstoque) {
        this.nome = nome;
        this.codigoFabricante = codigoFabricante;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public PecaEntity() {

    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCodigoFabricante() {
        return codigoFabricante;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Integer getQuantidadeEstoque() {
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

    public void setCodigoFabricante(String codigoFabricante) {
        this.codigoFabricante = codigoFabricante;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}