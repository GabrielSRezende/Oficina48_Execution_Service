package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.IniciarExecucaoUseCase;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.stereotype.Component;

@Component
public class ExecucaoSolicitadaConsumer {

    private final IniciarExecucaoUseCase useCase;

    public ExecucaoSolicitadaConsumer(IniciarExecucaoUseCase useCase) {
        this.useCase = useCase;
    }

    @SqsListener("${queue.execucao-solicitada}${SUFIXO_LOCAL:}")
    public void receber(ExecucaoSolicitadaEvent evento) {

        System.out.println("Chegou aqui!");

        useCase.executar(evento);

    }
}
