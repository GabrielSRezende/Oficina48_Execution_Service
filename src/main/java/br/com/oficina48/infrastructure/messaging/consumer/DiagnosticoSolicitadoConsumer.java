package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.IniciarDiagnosticoUseCase;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DiagnosticoSolicitadoConsumer {

    private final IniciarDiagnosticoUseCase useCase;

    public DiagnosticoSolicitadoConsumer(IniciarDiagnosticoUseCase useCase) {
        this.useCase = useCase;
    }

    @SqsListener("${queue.diagnostico-solicitado:diagnostico-solicitado}${SUFIXO_LOCAL:}")
    public void receber(DiagnosticoSolicitadoEvent evento) {
        log.info("\nMensagem recebida em: diagnostico-solicitado. Mensagem: \n{}", evento);
        try {
            useCase.executar(evento);
        } catch (Exception e) {
            System.err.println("Erro ao processar evento: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
