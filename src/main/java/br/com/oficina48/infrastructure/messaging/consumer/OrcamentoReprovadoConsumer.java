package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.CancelarOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoReprovadoEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrcamentoReprovadoConsumer {

    private final CancelarOrdemServicoUseCase useCase;

    public OrcamentoReprovadoConsumer(CancelarOrdemServicoUseCase useCase) {
        this.useCase = useCase;
    }

    @SqsListener("${queue.orcamento-reprovado-execution:orcamento-reprovado-execution}${SUFIXO_LOCAL:}")
    public void receber(OrcamentoReprovadoEvent evento) {
        log.info("\nMensagem recebida em: orcamento-reprovado-execution. Mensagem: \n{}", evento);
        useCase.executar(evento);
    }
}
