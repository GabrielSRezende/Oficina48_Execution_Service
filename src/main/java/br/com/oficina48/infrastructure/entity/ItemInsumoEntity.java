package br.com.oficina48.infrastructure.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.math.BigDecimal;

@Document(collection = "itens_insumo")
public class ItemInsumoEntity {

    @Id
    private Long id;

    private Long ordemServico;

    @DocumentReference
    private InsumoEntity insumo;

    private BigDecimal quantidade;

    private BigDecimal valorUnitario;

    /* GETTERS / SETTERS */

    public Long getId() {
        return id;
    }

    public Long getOrdemServico() {
        return ordemServico;
    }

    public InsumoEntity getInsumo() {
        return insumo;
    }

    public BigDecimal getQuantidade() {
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

    public void setInsumo(InsumoEntity insumo) {
        this.insumo = insumo;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }
}