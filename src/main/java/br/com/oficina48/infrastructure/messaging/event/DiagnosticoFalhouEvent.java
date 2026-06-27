package br.com.oficina48.infrastructure.messaging.event;

import java.time.Instant;

public record DiagnosticoFalhouEvent(
        String eventVersion,
        String sagaId,
        Long ordemServicoId,
        String status,
        Instant timestamp,
        Long veiculoId,
        String placaVeiculo,
        String modeloVeiculo,
        String motivoFalha
) {
}
