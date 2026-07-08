package br.com.oficina48.infrastructure.messaging.producer;

import br.com.oficina48.infrastructure.messaging.event.ComunicarFalhaEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import br.com.oficina48.infrastructure.properties.QueueProperties;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.operations.SqsSendOptions;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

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
        deveEnviarNaFilaConfigurada(
                producer -> producer.enviarDiagnosticoFinalizado(new DiagnosticoFinalizadoEvent(
                        "saga-1",
                        1L,
                        LocalDateTime.now(),
                        StatusOrdemServico.EM_DIAGNOSTICO,
                        List.of(),
                        List.of(),
                        List.of()
                )),
                QUEUE_PROPERTIES.diagnosticoFinalizado()
        );
    }

    @Test
    void deveEnviarExecucaoFinalizadaNaFilaConfigurada() {
        deveEnviarNaFilaConfigurada(
                producer -> producer.enviarExecucaoFinalizada(new ExecucaoFinalizadaEvent(1L)),
                QUEUE_PROPERTIES.execucaoFinalizada()
        );
    }

    @Test
    void deveComunicarFalhaNaFilaConfigurada() {
        deveEnviarNaFilaConfigurada(
                producer -> producer.comunicarFalha(new ComunicarFalhaEvent(1L, "saga-1", br.com.oficina48.domain.enums.MotivoErro.EQUIPAMENTO_DIAGNOSTICO_OFFLINE)),
                QUEUE_PROPERTIES.falhaExecutionService()
        );
    }

    private void deveEnviarNaFilaConfigurada(Consumer<SqsProducer> acao, String filaEsperada) {
        SqsTemplate sqsTemplate = mock(SqsTemplate.class);
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
        SqsProducer producer = new SqsProducer(sqsTemplate, objectMapper, QUEUE_PROPERTIES);

        acao.accept(producer);

        ArgumentCaptor<Consumer<SqsSendOptions<String>>> captor = ArgumentCaptor.forClass(Consumer.class);
        verify(sqsTemplate).send(captor.capture());

        FakeSendOptions options = new FakeSendOptions();
        captor.getValue().accept(options);

        assertEquals(filaEsperada, options.queue);
    }

    private static final class FakeSendOptions implements SqsSendOptions<String> {
        private String queue;

        @Override
        public SqsSendOptions<String> queue(String queue) {
            this.queue = queue;
            return this;
        }

        @Override
        public SqsSendOptions<String> payload(String payload) {
            return this;
        }

        @Override
        public SqsSendOptions<String> header(String name, Object value) {
            return this;
        }

        @Override
        public SqsSendOptions<String> headers(java.util.Map<String, Object> headers) {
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
