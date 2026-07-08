package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.IniciarDiagnosticoUseCase;
import br.com.oficina48.domain.model.*;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DiagnosticoSolicitadoConsumer {

    private final IniciarDiagnosticoUseCase useCase;
    private final ObjectMapper objectMapper;

    public DiagnosticoSolicitadoConsumer(IniciarDiagnosticoUseCase useCase, ObjectMapper objectMapper) {
        this.useCase = useCase;
        this.objectMapper = objectMapper;
    }

    @SqsListener("${queue.diagnostico-solicitado:diagnostico-solicitado}")
    public void receber(Message<String> message) {
        log.info("\nMensagem recebida em: diagnostico-solicitado. Mensagem: \n{}", message);
        try {
            DiagnosticoSolicitadoEvent evento = objectMapper.readValue(
                    message.getPayload(),
                    DiagnosticoSolicitadoEvent.class
            );

            useCase.executar(evento);

        } catch (Exception e) {
            System.err.println("Erro ao processar evento: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
