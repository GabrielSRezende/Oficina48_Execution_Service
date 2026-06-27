package br.com.oficina48.domain.saga;

import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.InsumoEvent;
import br.com.oficina48.infrastructure.messaging.event.PecaEvent;
import br.com.oficina48.infrastructure.messaging.event.ServicoEvent;
import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "diagnostico_sagas")
public class DiagnosticoSaga {

    @Id
    private String id;

    @Indexed(unique = true)
    private String sagaId;

    @Indexed(unique = true)
    private Long ordemServicoId;

    private Long veiculoId;
    private String placaVeiculo;
    private String modeloVeiculo;
    private DiagnosticoSagaStatus status;
    private DiagnosticoSolicitadoEvent solicitacaoOriginal;
    private List<ServicoEvent> servicos;
    private List<PecaEvent> pecas;
    private List<InsumoEvent> insumos;
    private String observacaoDiagnostico;
    private Integer callbackTentativas;
    private Boolean callbackPendente;
    private String erroUltimoCallback;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant diagnosticoConcluidoEm;

    public static DiagnosticoSaga nova(String sagaId, DiagnosticoSolicitadoEvent event, Instant now) {
        DiagnosticoSaga saga = new DiagnosticoSaga();
        saga.setSagaId(sagaId);
        saga.setOrdemServicoId(event.ordemServicoId());
        saga.setVeiculoId(event.veiculoId());
        saga.setPlacaVeiculo(event.placaVeiculo());
        saga.setModeloVeiculo(event.modeloVeiculo());
        saga.setSolicitacaoOriginal(event);
        saga.setStatus(DiagnosticoSagaStatus.RECEBIDO);
        saga.setCallbackTentativas(0);
        saga.setCallbackPendente(false);
        saga.setCreatedAt(now);
        saga.setUpdatedAt(now);
        return saga;
    }

    public void marcarEmProcessamento(Instant now) {
        this.status = DiagnosticoSagaStatus.EM_PROCESSAMENTO;
        this.updatedAt = now;
    }

    public void registrarResultado(
            List<ServicoEvent> servicos,
            List<PecaEvent> pecas,
            List<InsumoEvent> insumos,
            String observacaoDiagnostico,
            Instant now
    ) {
        this.servicos = servicos;
        this.pecas = pecas;
        this.insumos = insumos;
        this.observacaoDiagnostico = observacaoDiagnostico;
        this.status = DiagnosticoSagaStatus.DIAGNOSTICO_CONCLUIDO;
        this.callbackPendente = false;
        this.erroUltimoCallback = null;
        this.diagnosticoConcluidoEm = now;
        this.updatedAt = now;
    }

    public void registrarFalhaCallback(String erro, Instant now) {
        this.callbackTentativas = this.callbackTentativas == null ? 1 : this.callbackTentativas + 1;
        this.callbackPendente = true;
        this.erroUltimoCallback = erro;
        this.status = DiagnosticoSagaStatus.CALLBACK_PENDENTE;
        this.updatedAt = now;
    }

    public void marcarConcluida(Instant now) {
        this.status = DiagnosticoSagaStatus.CONCLUIDO;
        this.callbackPendente = false;
        this.erroUltimoCallback = null;
        this.updatedAt = now;
    }

    public void marcarFalha(DiagnosticoSagaStatus status, String motivo, Instant now) {
        this.status = status;
        this.callbackPendente = false;
        this.erroUltimoCallback = motivo;
        this.updatedAt = now;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSagaId() {
        return sagaId;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    public Long getOrdemServicoId() {
        return ordemServicoId;
    }

    public void setOrdemServicoId(Long ordemServicoId) {
        this.ordemServicoId = ordemServicoId;
    }

    public Long getVeiculoId() {
        return veiculoId;
    }

    public void setVeiculoId(Long veiculoId) {
        this.veiculoId = veiculoId;
    }

    public String getPlacaVeiculo() {
        return placaVeiculo;
    }

    public void setPlacaVeiculo(String placaVeiculo) {
        this.placaVeiculo = placaVeiculo;
    }

    public String getModeloVeiculo() {
        return modeloVeiculo;
    }

    public void setModeloVeiculo(String modeloVeiculo) {
        this.modeloVeiculo = modeloVeiculo;
    }

    public DiagnosticoSagaStatus getStatus() {
        return status;
    }

    public void setStatus(DiagnosticoSagaStatus status) {
        this.status = status;
    }

    public DiagnosticoSolicitadoEvent getSolicitacaoOriginal() {
        return solicitacaoOriginal;
    }

    public void setSolicitacaoOriginal(DiagnosticoSolicitadoEvent solicitacaoOriginal) {
        this.solicitacaoOriginal = solicitacaoOriginal;
    }

    public List<ServicoEvent> getServicos() {
        return servicos;
    }

    public void setServicos(List<ServicoEvent> servicos) {
        this.servicos = servicos;
    }

    public List<PecaEvent> getPecas() {
        return pecas;
    }

    public void setPecas(List<PecaEvent> pecas) {
        this.pecas = pecas;
    }

    public List<InsumoEvent> getInsumos() {
        return insumos;
    }

    public void setInsumos(List<InsumoEvent> insumos) {
        this.insumos = insumos;
    }

    public String getObservacaoDiagnostico() {
        return observacaoDiagnostico;
    }

    public void setObservacaoDiagnostico(String observacaoDiagnostico) {
        this.observacaoDiagnostico = observacaoDiagnostico;
    }

    public Integer getCallbackTentativas() {
        return callbackTentativas;
    }

    public void setCallbackTentativas(Integer callbackTentativas) {
        this.callbackTentativas = callbackTentativas;
    }

    public Boolean getCallbackPendente() {
        return callbackPendente;
    }

    public void setCallbackPendente(Boolean callbackPendente) {
        this.callbackPendente = callbackPendente;
    }

    public String getErroUltimoCallback() {
        return erroUltimoCallback;
    }

    public void setErroUltimoCallback(String erroUltimoCallback) {
        this.erroUltimoCallback = erroUltimoCallback;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getDiagnosticoConcluidoEm() {
        return diagnosticoConcluidoEm;
    }

    public void setDiagnosticoConcluidoEm(Instant diagnosticoConcluidoEm) {
        this.diagnosticoConcluidoEm = diagnosticoConcluidoEm;
    }
}
