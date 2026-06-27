package br.com.oficina48.application.model;

import br.com.oficina48.infrastructure.messaging.event.InsumoEvent;
import br.com.oficina48.infrastructure.messaging.event.PecaEvent;
import br.com.oficina48.infrastructure.messaging.event.ServicoEvent;
import java.util.List;

public record DiagnosticoResultado(
        List<ServicoEvent> servicos,
        List<PecaEvent> pecas,
        List<InsumoEvent> insumos,
        String observacao
) {
}
