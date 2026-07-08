package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Peca;

import java.math.BigDecimal;

public record PecaResponse (
    String id,
    String nome,
    String codigoFabricante,
    BigDecimal preco,
    Integer quantidadeEstoque
    ){

    public static PecaResponse fromModel(Peca peca) {
        return new PecaResponse(peca.getId(), peca.getNome(), peca.getCodigoFabricante(), peca.getPreco(), peca.getQuantidadeEstoque());
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public String nome() {
        return nome;
    }

    @Override
    public String codigoFabricante() {
        return codigoFabricante;
    }

    @Override
    public BigDecimal preco() {
        return preco;
    }

    @Override
    public Integer quantidadeEstoque() {
        return quantidadeEstoque;
    }
}

