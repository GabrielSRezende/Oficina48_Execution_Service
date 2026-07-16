package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.usecase.FinalizarExecucaoUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExecucaoControllerTest {

    @Mock
    private FinalizarExecucaoUseCase useCase;

    @InjectMocks
    private ExecucaoController controller;

    @Test
    void deveFinalizarExecucaoComSucesso() {
        Long ordemServicoId = 1L;

        controller.finalizar(ordemServicoId);

        verify(useCase).executar(ordemServicoId);
    }

    @Test
    void devePropagarExcecaoQuandoUseCaseFalhar() {
        Long ordemServicoId = 1L;

        doThrow(new RuntimeException("Erro ao finalizar execução"))
                .when(useCase)
                .executar(ordemServicoId);

        assertThrows(RuntimeException.class, () -> controller.finalizar(ordemServicoId));

        verify(useCase).executar(ordemServicoId);
    }
}