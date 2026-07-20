package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoReprovadoEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CancelarOrdemServicoUseCaseTest {

    @Mock
    private OrdemServicoRepository repository;

    @InjectMocks
    private CancelarOrdemServicoUseCase useCase;

    @Test
    void deveCancelarOrdemServicoComSucesso() {
        Long ordemServicoId = 1L;

        OrcamentoReprovadoEvent evento = new OrcamentoReprovadoEvent(
                ordemServicoId,
                "saga-123"
        );

        OrdemServico ordemServico = mock(OrdemServico.class);

        when(repository.buscarPorId(ordemServicoId)).thenReturn(Optional.of(ordemServico));

        useCase.executar(evento);

        verify(ordemServico).cancelarOrdemServico();
        verify(repository).salvar(ordemServico);
    }

    @Test
    void deveLancarExcecaoQuandoOrdemServicoNaoForEncontrada() {
        Long ordemServicoId = 1L;

        OrcamentoReprovadoEvent evento = new OrcamentoReprovadoEvent(
                ordemServicoId,
                "saga-123"
        );

        when(repository.buscarPorId(ordemServicoId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> useCase.executar(evento));

        verify(repository, never()).salvar(any());
    }
}