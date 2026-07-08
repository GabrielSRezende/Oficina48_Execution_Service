package br.com.oficina48.infrastructure.messaging.event;

import br.com.oficina48.domain.enums.MotivoErro;

public record ComunicarFalhaEvent(
        Long ordemServicoId,
        String sagaId,
        MotivoErro motivoErro
) {
}