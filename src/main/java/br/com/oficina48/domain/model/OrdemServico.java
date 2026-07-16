package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.MotivoErro;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.infrastructure.entity.OrdemServicoEntity;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;

import java.time.LocalDateTime;

public class OrdemServico {

    private String sagaId;
    private Long ordemServicoId;
    private StatusOrdemServico status;
    private LocalDateTime occurredAt;
    private Long veiculoId;
    private MotivoErro motivoErro;

    public OrdemServico() {
    }

    public OrdemServico(DiagnosticoSolicitadoEvent event) {
        this.ordemServicoId = event.ordemServicoId();
        this.sagaId = event.sagaId();
        this.occurredAt = event.occurredAt();
        this.veiculoId = event.veiculoId();
    }

    public OrdemServico(OrdemServicoEntity entity) {
        this.ordemServicoId = entity.getOrdemServicoId();
        this.sagaId = entity.getSagaId();
        this.motivoErro = entity.getMotivoErro();
    }

    public Long getOrdemServicoId() {
        return ordemServicoId;
    }

    public String getSagaId() {
        return sagaId;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public Long getVeiculoId() {
        return veiculoId;
    }

    public MotivoErro getMotivoErro() {
        return motivoErro;
    }

    public void iniciarDiagnostico() {
        this.status = StatusOrdemServico.EM_DIAGNOSTICO;
        this.occurredAt = LocalDateTime.now();
    }

    public void iniciarExecucao() {
        this.status = StatusOrdemServico.EM_EXECUCAO;
        this.occurredAt = LocalDateTime.now();
    }

    public void finalizarDiagnostico() {
        this.status = StatusOrdemServico.FINALIZADA;
        this.occurredAt = LocalDateTime.now();
    }

    public void adicionarErro(MotivoErro motivoErro) {
        this.motivoErro = motivoErro;
        this.occurredAt = LocalDateTime.now();
    }

    public void cancelarOrdemServico() {
        this.status = StatusOrdemServico.CANCELADA;
        this.occurredAt = LocalDateTime.now();
    }
}