package br.com.oficina48.application.usecase;

import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;

public class FinalizarExecucaoUseCase {

    private final SqsProducer producer;

    public FinalizarExecucaoUseCase(SqsProducer producer) {
        this.producer = producer;
    }

    public void executar(Long ordemServicoId) {

        producer.enviarExecucaoFinalizada(
                new ExecucaoFinalizadaEvent(ordemServicoId)
        );
    }
}