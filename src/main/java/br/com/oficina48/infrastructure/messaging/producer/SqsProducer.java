package br.com.oficina48.infrastructure.messaging.producer;

import br.com.oficina48.infrastructure.messaging.event.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SqsProducer {

    private final SqsTemplate sqsTemplate;
    private final ObjectMapper objectMapper;

    public SqsProducer(SqsTemplate sqsTemplate, ObjectMapper objectMapper) {
        this.sqsTemplate = sqsTemplate;
        this.objectMapper = objectMapper;
    }

    public void enviarDiagnosticoFinalizado(DiagnosticoFinalizadoEvent evento) {

        try {
            String json = objectMapper.writeValueAsString(evento);

            sqsTemplate.send(to -> to
                    .queue("diagnostico-finalizado")
                    .payload(json)
            );

        } catch (JsonProcessingException e) {
            log.error("Erro ao serializar DiagnosticoFinalizadoEvent", e);
            throw new RuntimeException(e);
        }
    }

    public void enviarExecucaoFinalizada(ExecucaoFinalizadaEvent evento) {

        try {
            String json = objectMapper.writeValueAsString(evento);

            sqsTemplate.send(to -> to
                    .queue("execucao-finalizada")
                    .payload(json)
            );

        } catch (JsonProcessingException e) {
            log.error("Erro ao serializar ExecucaoFinalizadaEvent", e);
            throw new RuntimeException(e);
        }
    }

    public void comunicarFalha(ComunicarFalhaEvent evento) {

        try {
            String json = objectMapper.writeValueAsString(evento);

            sqsTemplate.send(to -> to
                    .queue("falha-execution-service")
                    .payload(json)
            );

        } catch (JsonProcessingException e) {
            log.error("Erro ao serializar ComunicarFalhaEvent", e);
            throw new RuntimeException(e);
        }
    }}