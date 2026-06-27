package br.com.oficina48.application.service;

import br.com.oficina48.application.model.DiagnosticoResultado;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;

public interface DiagnosticoService {

    DiagnosticoResultado executar(DiagnosticoSolicitadoEvent event);
}
