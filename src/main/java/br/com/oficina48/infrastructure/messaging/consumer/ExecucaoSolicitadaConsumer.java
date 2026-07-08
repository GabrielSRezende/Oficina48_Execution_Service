package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.IniciarExecucaoUseCase;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ExecucaoSolicitadaConsumer {

    private final IniciarExecucaoUseCase useCase;

    public ExecucaoSolicitadaConsumer(IniciarExecucaoUseCase useCase) {
        this.useCase = useCase;
    }

    @SqsListener("${queue.execucao-solicitada:execucao-solicitada}")
    public void receber(ExecucaoSolicitadaEvent evento) {
        log.info("\nMensagem recebida em: execucao-solicitada. Mensagem: \n{}", evento);
        useCase.executar(evento);
    }
}
