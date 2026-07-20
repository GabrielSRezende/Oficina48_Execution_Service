package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.IniciarDiagnosticoUseCase;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DiagnosticoSolicitadoConsumerTest {

    @Mock
    private IniciarDiagnosticoUseCase useCase;

    @InjectMocks
    private DiagnosticoSolicitadoConsumer consumer;

    @Test
    void deveReceberMensagemEExecutarUseCaseComSucesso() {
        DiagnosticoSolicitadoEvent evento = new DiagnosticoSolicitadoEvent(
                "saga-123",
                LocalDateTime.now(),
                1L,
                10L
        );

        consumer.receber(evento);

        verify(useCase).executar(evento);
    }

    @Test
    void deveLancarRuntimeExceptionQuandoUseCaseFalhar() {
        DiagnosticoSolicitadoEvent evento = new DiagnosticoSolicitadoEvent(
                "saga-123",
                LocalDateTime.now(),
                1L,
                10L
        );

        doThrow(new RuntimeException("Erro no processamento"))
                .when(useCase)
                .executar(evento);

        assertThrows(RuntimeException.class, () -> consumer.receber(evento));

        verify(useCase).executar(evento);
    }
}