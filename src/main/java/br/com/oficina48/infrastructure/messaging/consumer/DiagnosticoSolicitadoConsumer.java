package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.service.DiagnosticoSagaService;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DiagnosticoSolicitadoConsumer {

    private static final Logger log = LoggerFactory.getLogger(DiagnosticoSolicitadoConsumer.class);

    private final DiagnosticoSagaService diagnosticoSagaService;

    public DiagnosticoSolicitadoConsumer(DiagnosticoSagaService diagnosticoSagaService) {
        this.diagnosticoSagaService = diagnosticoSagaService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.diagnostico-solicitado}",
            groupId = "${app.kafka.consumer.group-id}",
            containerFactory = "diagnosticoSolicitadoKafkaListenerContainerFactory"
    )
    public void consumir(ConsumerRecord<String, DiagnosticoSolicitadoEvent> record, Acknowledgment acknowledgment) {
        DiagnosticoSolicitadoEvent event = record.value();
        log.info(
                "Mensagem Kafka recebida: topic={}, key={}, ordemServicoId={}",
                record.topic(),
                record.key(),
                event.ordemServicoId()
        );
        diagnosticoSagaService.processarSolicitacao(event);
        acknowledgment.acknowledge();
        log.info(
                "Diagnostico solicitado confirmado: ordemServicoId={}, veiculoId={}, placaVeiculo={}",
                event.ordemServicoId(),
                event.veiculoId(),
                event.placaVeiculo()
        );
    }
}
