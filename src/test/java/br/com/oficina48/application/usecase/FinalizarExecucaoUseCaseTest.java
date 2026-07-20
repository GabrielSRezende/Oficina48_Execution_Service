package br.com.oficina48.application.usecase;

import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import br.com.oficina48.infrastructure.SqsProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinalizarExecucaoUseCaseTest {

    @Mock
    private SqsProducer producer;

    @InjectMocks
    private FinalizarExecucaoUseCase useCase;

    @Test
    void deveEnviarEventoDeExecucaoFinalizadaComSucesso() {
        Long ordemServicoId = 10L;

        useCase.executar(ordemServicoId);

        ArgumentCaptor<ExecucaoFinalizadaEvent> captor = ArgumentCaptor.forClass(ExecucaoFinalizadaEvent.class);

        verify(producer).enviarExecucaoFinalizada(captor.capture());
    }

    @Test
    void devePropagarExcecaoQuandoProducerFalhar() {
        Long ordemServicoId = 10L;

        doThrow(new RuntimeException("Falha ao enviar mensagem"))
                .when(producer)
                .enviarExecucaoFinalizada(any(ExecucaoFinalizadaEvent.class));

        assertThrows(RuntimeException.class, () -> useCase.executar(ordemServicoId));

        verify(producer).enviarExecucaoFinalizada(any(ExecucaoFinalizadaEvent.class));
    }
}