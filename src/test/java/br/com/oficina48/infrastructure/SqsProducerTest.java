package br.com.oficina48.infrastructure;

import br.com.oficina48.domain.enums.MotivoErro;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.infrastructure.messaging.EventMapper;
import br.com.oficina48.infrastructure.messaging.event.ComunicarFalhaEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import br.com.oficina48.infrastructure.properties.QueueProperties;
import io.awspring.cloud.sqs.operations.SqsSendOptions;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class SqsProducerTest {

    private static final QueueProperties QUEUE_PROPERTIES = new QueueProperties(
            "diagnostico-solicitado",
            "execucao-solicitada",
            "diagnostico-finalizado",
            "execucao-finalizada",
            "falha-execution-service"
    );

    @Test
    void deveEnviarDiagnosticoFinalizadoNaFilaConfigurada() {
        DiagnosticoFinalizadoEvent evento = new DiagnosticoFinalizadoEvent(
                "saga-1",
                1L,
                LocalDateTime.now(),
                StatusOrdemServico.EM_DIAGNOSTICO,
                List.of(),
                List.of(),
                List.of()
        );

        deveEnviarNaFilaConfigurada(
                producer -> producer.enviarDiagnosticoFinalizado(evento),
                evento,
                QUEUE_PROPERTIES.diagnosticoFinalizado()
        );
    }

    @Test
    void deveEnviarExecucaoFinalizadaNaFilaConfigurada() {
        ExecucaoFinalizadaEvent evento = new ExecucaoFinalizadaEvent(1L);

        deveEnviarNaFilaConfigurada(
                producer -> producer.enviarExecucaoFinalizada(evento),
                evento,
                QUEUE_PROPERTIES.execucaoFinalizada()
        );
    }

    @Test
    void deveComunicarFalhaNaFilaConfigurada() {
        ComunicarFalhaEvent evento = new ComunicarFalhaEvent(
                1L,
                "saga-1",
                MotivoErro.EQUIPAMENTO_DIAGNOSTICO_OFFLINE
        );

        deveEnviarNaFilaConfigurada(
                producer -> producer.comunicarFalha(evento),
                evento,
                QUEUE_PROPERTIES.falhaExecutionService()
        );
    }

    private void deveEnviarNaFilaConfigurada(
            Consumer<SqsProducer> acao,
            Object evento,
            String filaEsperada
    ) {
        SqsTemplate sqsTemplate = mock(SqsTemplate.class);
        EventMapper eventMapper = mock(EventMapper.class);

        String payloadEsperado = "{\"evento\":\"teste\"}";

        when(eventMapper.toJson(evento)).thenReturn(payloadEsperado);

        SqsProducer producer = new SqsProducer(
                sqsTemplate,
                QUEUE_PROPERTIES,
                eventMapper
        );

        acao.accept(producer);

        ArgumentCaptor<Consumer<SqsSendOptions<String>>> captor =
                ArgumentCaptor.forClass(Consumer.class);

        verify(eventMapper).toJson(evento);
        verify(sqsTemplate).send(captor.capture());

        FakeSendOptions options = new FakeSendOptions();

        captor.getValue().accept(options);

        assertEquals(filaEsperada, options.queue);
        assertEquals(payloadEsperado, options.payload);
    }

    private static final class FakeSendOptions implements SqsSendOptions<String> {

        private String queue;
        private String payload;

        @Override
        public SqsSendOptions<String> queue(String queue) {
            this.queue = queue;
            return this;
        }

        @Override
        public SqsSendOptions<String> payload(String payload) {
            this.payload = payload;
            return this;
        }

        @Override
        public SqsSendOptions<String> header(String name, Object value) {
            return this;
        }

        @Override
        public SqsSendOptions<String> headers(Map<String, Object> headers) {
            return this;
        }

        @Override
        public SqsSendOptions<String> delaySeconds(Integer delaySeconds) {
            return this;
        }

        @Override
        public SqsSendOptions<String> messageGroupId(String messageGroupId) {
            return this;
        }

        @Override
        public SqsSendOptions<String> messageDeduplicationId(String messageDeduplicationId) {
            return this;
        }
    }
}