package br.com.oficina48.infrastructure.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "itens_servico")
public class ItemServicoEntity {

    @Id
    private Long id;

    private Long ordemServico;

    @DocumentReference
    private ServicoEntity servico;

    private Integer quantidade;

    private BigDecimal valorUnitario;

    private LocalDateTime inicioExecucao;
    private LocalDateTime fimExecucao;

    public Long getId() {
        return id;
    }

    public Long getOrdemServico() {
        return ordemServico;
    }

    public ServicoEntity getServico() {
        return servico;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public LocalDateTime getInicioExecucao() {
        return inicioExecucao;
    }

    public LocalDateTime getFimExecucao() {
        return fimExecucao;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setOrdemServico(Long ordemServico) {
        this.ordemServico = ordemServico;
    }

    public void setServico(ServicoEntity servico) {
        this.servico = servico;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public void setInicioExecucao(LocalDateTime inicioExecucao) {
        this.inicioExecucao = inicioExecucao;
    }

    public void setFimExecucao(LocalDateTime fimExecucao) {
        this.fimExecucao = fimExecucao;
    }
}