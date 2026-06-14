package br.com.oficina48.infrastructure.messaging.event;

import java.time.Instant;
import java.util.List;

public record DiagnosticoConcluidoEvent(
        String eventVersion,
        String sagaId,
        Long ordemServicoId,
        String status,
        Instant timestamp,
        Long veiculoId,
        String placaVeiculo,
        String modeloVeiculo,
        List<ServicoEvent> servicos,
        List<PecaEvent> pecas,
        List<InsumoEvent> insumos,
        String observacao
) {
}
