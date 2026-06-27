package br.com.oficina48.infrastructure.http.dto;

import br.com.oficina48.domain.saga.DiagnosticoSaga;
import br.com.oficina48.infrastructure.messaging.event.InsumoEvent;
import br.com.oficina48.infrastructure.messaging.event.PecaEvent;
import br.com.oficina48.infrastructure.messaging.event.ServicoEvent;
import java.time.Instant;
import java.util.List;

public record DiagnosticoResultadoCallbackRequest(
        String sagaId,
        Long ordemServicoId,
        String status,
        List<ServicoEvent> servicos,
        List<PecaEvent> pecas,
        List<InsumoEvent> insumos,
        String observacao,
        Instant diagnosticoConcluidoEm
) {
    public static DiagnosticoResultadoCallbackRequest from(DiagnosticoSaga saga) {
        return new DiagnosticoResultadoCallbackRequest(
                saga.getSagaId(),
                saga.getOrdemServicoId(),
                saga.getStatus().name(),
                saga.getServicos(),
                saga.getPecas(),
                saga.getInsumos(),
                saga.getObservacaoDiagnostico(),
                saga.getDiagnosticoConcluidoEm()
        );
    }
}
