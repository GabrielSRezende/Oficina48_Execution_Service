package br.com.oficina48.infrastructure.messaging.event;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;

import java.time.LocalDateTime;
import java.util.List;

public record DiagnosticoFinalizadoEvent(
        String sagaId,
        Long ordemServicoId,
        LocalDateTime occurredAt,
        StatusOrdemServico status,
        List<DiagnosticoItemEvent> insumos,
        List<DiagnosticoItemEvent> pecas,
        List<DiagnosticoItemEvent> servicos
) {

    public DiagnosticoFinalizadoEvent(
            OrdemServico ordemServico,
            List<DiagnosticoItemEvent> insumos,
            List<DiagnosticoItemEvent> pecas,
            List<DiagnosticoItemEvent> servicos
    ) {
        this(
                ordemServico.getSagaId(),
                ordemServico.getOrdemServicoId(),
                LocalDateTime.now(),
                ordemServico.getStatus(),
                insumos,
                pecas,
                servicos
        );
    }
}
