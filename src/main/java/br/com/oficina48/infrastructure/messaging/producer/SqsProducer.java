package br.com.oficina48.infrastructure.messaging.producer;

import br.com.oficina48.infrastructure.messaging.EventMapper;
import br.com.oficina48.infrastructure.messaging.event.*;
import br.com.oficina48.infrastructure.properties.QueueProperties;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SqsProducer {

    private final SqsTemplate sqsTemplate;
    private final QueueProperties queueProperties;
    private final EventMapper eventMapper;

    public SqsProducer(SqsTemplate sqsTemplate,
                       QueueProperties queueProperties, EventMapper eventMapper) {
        this.sqsTemplate = sqsTemplate;
        this.queueProperties = queueProperties;
        this.eventMapper = eventMapper;
    }

    public void enviarDiagnosticoFinalizado(DiagnosticoFinalizadoEvent evento) {
        String json = eventMapper.toJson(evento);
        this.send(queueProperties.diagnosticoFinalizado(), json);
    }

    public void enviarExecucaoFinalizada(ExecucaoFinalizadaEvent evento) {
        String json = eventMapper.toJson(evento);
        this.send(queueProperties.execucaoFinalizada(), json);
    }

    public void comunicarFalha(ComunicarFalhaEvent evento) {
        String json = eventMapper.toJson(evento);
        this.send(queueProperties.falhaExecutionService(), json);
    }

    private void send(String queue, String payload) {
        this.sqsTemplate.send(to -> to
                .queue(queue)
                .payload(payload));
    }

}
