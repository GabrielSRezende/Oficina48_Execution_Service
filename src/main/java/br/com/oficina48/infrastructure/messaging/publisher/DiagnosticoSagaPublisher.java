package br.com.oficina48.infrastructure.messaging.publisher;

import br.com.oficina48.domain.saga.DiagnosticoSaga;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoConcluidoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFalhouEvent;
import br.com.oficina48.infrastructure.properties.KafkaTopicProperties;
import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DiagnosticoSagaPublisher {

    private static final Logger log = LoggerFactory.getLogger(DiagnosticoSagaPublisher.class);
    private static final String EVENT_VERSION = "1";

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopicProperties kafkaTopicProperties;
    private final Clock clock;

    public DiagnosticoSagaPublisher(
            KafkaTemplate<String, Object> kafkaTemplate,
            KafkaTopicProperties kafkaTopicProperties,
            Clock clock
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaTopicProperties = kafkaTopicProperties;
        this.clock = clock;
    }

    public void publicarConclusao(DiagnosticoSaga saga) {
        DiagnosticoConcluidoEvent event = new DiagnosticoConcluidoEvent(
                EVENT_VERSION,
                saga.getSagaId(),
                saga.getOrdemServicoId(),
                saga.getStatus().name(),
                Instant.now(clock),
                saga.getVeiculoId(),
                saga.getPlacaVeiculo(),
                saga.getModeloVeiculo(),
                saga.getServicos(),
                saga.getPecas(),
                saga.getInsumos(),
                saga.getObservacaoDiagnostico()
        );

        kafkaTemplate.send(kafkaTopicProperties.diagnosticoConcluido(), messageKeyOf(saga), event);
        log.info("Evento diagnostico-concluido publicado: sagaId={}, ordemServicoId={}", saga.getSagaId(), saga.getOrdemServicoId());
    }

    public void publicarFalha(DiagnosticoSaga saga, String motivoFalha) {
        DiagnosticoFalhouEvent event = new DiagnosticoFalhouEvent(
                EVENT_VERSION,
                saga.getSagaId(),
                saga.getOrdemServicoId(),
                saga.getStatus().name(),
                Instant.now(clock),
                saga.getVeiculoId(),
                saga.getPlacaVeiculo(),
                saga.getModeloVeiculo(),
                motivoFalha
        );

        kafkaTemplate.send(kafkaTopicProperties.diagnosticoFalhou(), messageKeyOf(saga), event);
        log.info("Evento diagnostico-falhou publicado: sagaId={}, ordemServicoId={}", saga.getSagaId(), saga.getOrdemServicoId());
    }

    private String messageKeyOf(DiagnosticoSaga saga) {
        return saga.getOrdemServicoId() == null ? saga.getSagaId() : saga.getOrdemServicoId().toString();
    }
}
