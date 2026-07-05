package br.com.oficina48.application.dto;

import br.com.oficina48.domain.model.Servico;

import java.math.BigDecimal;

public record ServicoResponse(String id, String nome, String descricao, BigDecimal precoBase) {

    public static ServicoResponse fromModel(Servico model) {
        return new ServicoResponse(model.getId(), model.getNome(), model.getDescricao(), model.getPrecoBase());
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
    public String descricao() {
        return descricao;
    }

    @Override
    public BigDecimal precoBase() {
        return precoBase;
    }
}
