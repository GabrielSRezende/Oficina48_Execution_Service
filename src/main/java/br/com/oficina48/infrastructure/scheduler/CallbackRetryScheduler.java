package br.com.oficina48.infrastructure.scheduler;

import br.com.oficina48.application.service.DiagnosticoSagaService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CallbackRetryScheduler {

    private final DiagnosticoSagaService diagnosticoSagaService;

    public CallbackRetryScheduler(DiagnosticoSagaService diagnosticoSagaService) {
        this.diagnosticoSagaService = diagnosticoSagaService;
    }

    @Scheduled(
            fixedDelayString = "${app.saga.callback-retry.fixed-delay}",
            initialDelayString = "${app.saga.callback-retry.initial-delay}"
    )
    public void reprocessarPendencias() {
        diagnosticoSagaService.reprocessarCallbacksPendentes();
    }
}
