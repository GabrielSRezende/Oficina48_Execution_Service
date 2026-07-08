package br.com.oficina48.infrastructure.entity;

import br.com.oficina48.domain.enums.MotivoErro;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "ordens_servico")
public class OrdemServicoEntity {

    @Id
    private Long ordemServicoId;

    private String sagaId;

    private StatusOrdemServico status;

    private LocalDateTime occurredAt;

    private MotivoErro motivoErro;

    public Long getOrdemServicoId() {
        return ordemServicoId;
    }

    public void setOrdemServicoId(Long ordemServicoId) {
        this.ordemServicoId = ordemServicoId;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public void setStatus(StatusOrdemServico status) {
        this.status = status;
    }

    public LocalDateTime getDataInicio() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getSagaId() {
        return sagaId;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    public MotivoErro getMotivoErro() {
        return motivoErro;
    }

    public void setMotivoErro(MotivoErro motivoErro) {
        this.motivoErro = motivoErro;
    }
}