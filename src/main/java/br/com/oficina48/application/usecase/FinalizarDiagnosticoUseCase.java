package br.com.oficina48.application.usecase;

import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.transaction.annotation.Transactional;

public class FinalizarDiagnosticoUseCase {

    private final SqsProducer producer;

    public FinalizarDiagnosticoUseCase(SqsProducer producer) {
        this.producer = producer;
    }

    @Transactional
    public void executar(Long ordemServicoId) {

        producer.enviarDiagnosticoFinalizado(
                new DiagnosticoFinalizadoEvent(ordemServicoId)
        );
    }
}