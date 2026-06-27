package br.com.oficina48.infrastructure.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.math.BigDecimal;

@Document(collection = "itens_peca")
public class ItemPecaEntity {

    @Id
    private Long id;

    private Long ordemServico;

    @DocumentReference
    private PecaEntity peca;

    private Integer quantidade;

    private BigDecimal valorUnitario;

    /* GETTERS / SETTERS */

    public Long getId() {
        return id;
    }

    public Long getOrdemServico() {
        return ordemServico;
    }

    public PecaEntity getPeca() {
        return peca;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setOrdemServico(Long ordemServico) {
        this.ordemServico = ordemServico;
    }

    public void setPeca(PecaEntity peca) {
        this.peca = peca;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }
}