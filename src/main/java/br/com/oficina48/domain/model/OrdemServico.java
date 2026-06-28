package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;

import java.time.LocalDateTime;

public class OrdemServico {

    private String sagaId;
    private Long ordemServicoId;
    private StatusOrdemServico status;
    private LocalDateTime dataInicio;

    public OrdemServico() {
    }

    public OrdemServico(DiagnosticoSolicitadoEvent event) {
        this.ordemServicoId = event.ordemServicoId();
        this.sagaId = event.sagaId();
        this.dataInicio = LocalDateTime.now();
    }

    public Long getOrdemServicoId() {
        return ordemServicoId;
    }

    public void setOrdemServicoId(Long ordemServicoId) {
        this.ordemServicoId = ordemServicoId;
    }

    public String getSagaId() {
        return sagaId;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public void iniciarDiagnostico() {
        this.status = StatusOrdemServico.EM_DIAGNOSTICO;
    }

    public void iniciarExecucao() {
        this.status = StatusOrdemServico.EM_EXECUCAO;
        this.dataInicio = LocalDateTime.now();
    }

    public void finalizarDiagnostico() {
        this.status = StatusOrdemServico.FINALIZADA;
    }
}