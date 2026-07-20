package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.CancelarOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoReprovadoEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrcamentoReprovadoConsumerTest {

    @Mock
    private CancelarOrdemServicoUseCase useCase;

    @InjectMocks
    private OrcamentoReprovadoConsumer consumer;

    @Test
    void deveReceberMensagemEExecutarUseCaseComSucesso() {
        OrcamentoReprovadoEvent evento = new OrcamentoReprovadoEvent(
                1L,
                "saga-123"
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }

    @Test
    void deveLancarRuntimeExceptionQuandoUseCaseFalhar() {
        OrcamentoReprovadoEvent evento = new OrcamentoReprovadoEvent(
                1L,
                "saga-123"
        );

        doThrow(new RuntimeException("Erro no processamento"))
                .when(useCase)
                .executar(evento);

        assertThrows(RuntimeException.class, () -> consumer.receber(evento));

        verify(useCase).executar(evento);
    }
}