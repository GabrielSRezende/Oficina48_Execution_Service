package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IniciarDiagnosticoUseCaseTest {

    @Mock
    private OrdemServicoRepository repository;

    @InjectMocks
    private IniciarDiagnosticoUseCase useCase;

    @Test
    void deveIniciarDiagnosticoComSucesso() {
        DiagnosticoSolicitadoEvent evento = new DiagnosticoSolicitadoEvent(
                "saga-123",
                LocalDateTime.now(),
                1L,
                99L
        );

        useCase.executar(evento);

        ArgumentCaptor<OrdemServico> captor = ArgumentCaptor.forClass(OrdemServico.class);

        verify(repository).salvar(captor.capture());
    }

    @Test
    void devePropagarExcecaoQuandoRepositoryFalhar() {
        DiagnosticoSolicitadoEvent evento = new DiagnosticoSolicitadoEvent(
                "saga-123",
                LocalDateTime.now(),
                1L,
                99L
        );

        doThrow(new RuntimeException("Erro ao salvar"))
                .when(repository)
                .salvar(any(OrdemServico.class));

        assertThrows(RuntimeException.class, () -> useCase.executar(evento));

        verify(repository).salvar(any(OrdemServico.class));
    }
}