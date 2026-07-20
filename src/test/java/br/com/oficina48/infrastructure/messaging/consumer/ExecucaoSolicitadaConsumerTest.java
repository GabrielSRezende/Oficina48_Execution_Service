package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.IniciarExecucaoUseCase;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExecucaoSolicitadaConsumerTest {

    @Mock
    private IniciarExecucaoUseCase useCase;

    @InjectMocks
    private ExecucaoSolicitadaConsumer consumer;

    @Test
    void deveReceberMensagemEExecutarUseCaseComSucesso() {
        ExecucaoSolicitadaEvent evento = new ExecucaoSolicitadaEvent(
                "saga-123",
                LocalDateTime.now(),
                1L
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }

    @Test
    void deveLancarRuntimeExceptionQuandoUseCaseFalhar() {
        ExecucaoSolicitadaEvent evento = new ExecucaoSolicitadaEvent(
                "saga-123",
                LocalDateTime.now(),
                1L
        );

        doThrow(new RuntimeException("Erro no processamento"))
                .when(useCase)
                .executar(evento);

        assertThrows(RuntimeException.class, () -> consumer.receber(evento));

        verify(useCase).executar(evento);
    }
}