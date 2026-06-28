package br.com.oficina48.infrastructure.messaging.event;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;

import java.time.LocalDateTime;

public record DiagnosticoFinalizadoEvent(
        String sagaId,
        Long ordemServicoId,
        LocalDateTime occurredAt,
        StatusOrdemServico status
) {

    public DiagnosticoFinalizadoEvent(OrdemServico ordemServico) {
        this(ordemServico.getSagaId(), ordemServico.getOrdemServicoId(), LocalDateTime.now(), ordemServico.getStatus());
    }
}
