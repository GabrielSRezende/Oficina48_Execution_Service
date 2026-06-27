package br.com.oficina48.domain.model;

import br.com.oficina48.domain.enums.StatusOrdemServico;

import java.time.LocalDateTime;

public class OrdemServico {

    private Long ordemServicoId;
    private StatusOrdemServico status;
    private LocalDateTime dataInicio;

    public Long getOrdemServicoId() {
        return ordemServicoId;
    }

    public void setOrdemServicoId(Long ordemServicoId) {
        this.ordemServicoId = ordemServicoId;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public void iniciarDiagnostico() {
        this.status = StatusOrdemServico.EM_DIAGNOSTICO;
        this.dataInicio = LocalDateTime.now();
    }

    public void iniciarExecucao() {
        this.status = StatusOrdemServico.EM_EXECUCAO;
        this.dataInicio = LocalDateTime.now();
    }

    public void finalizar() {
        this.status = StatusOrdemServico.FINALIZADA;
    }
}