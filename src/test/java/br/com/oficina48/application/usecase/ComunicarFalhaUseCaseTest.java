package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.enums.MotivoErro;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import br.com.oficina48.infrastructure.messaging.event.ComunicarFalhaEvent;
import br.com.oficina48.infrastructure.SqsProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComunicarFalhaUseCaseTest {

    @Mock
    private OrdemServicoRepository ordemServicoRepository;

    @Mock
    private SqsProducer producer;

    @InjectMocks
    private ComunicarFalhaUseCase useCase;

    @Test
    void deveComunicarFalhaComSucesso() {
        Long ordemServicoId = 10L;
        MotivoErro motivoErro = MotivoErro.ORDEM_SERVICO_NAO_ENCONTRADA;

        OrdemServico ordemServico = mock(OrdemServico.class);

        when(ordemServicoRepository.buscarPorId(ordemServicoId))
                .thenReturn(Optional.of(ordemServico));
        when(ordemServico.getOrdemServicoId()).thenReturn(ordemServicoId);
        when(ordemServico.getSagaId()).thenReturn("saga-123");

        useCase.executar(motivoErro, ordemServicoId);

        verify(ordemServico).adicionarErro(motivoErro);
        verify(ordemServicoRepository).salvar(ordemServico);

        ArgumentCaptor<ComunicarFalhaEvent> captor = ArgumentCaptor.forClass(ComunicarFalhaEvent.class);
        verify(producer).comunicarFalha(captor.capture());
    }

    @Test
    void deveLancarExcecaoQuandoOrdemServicoNaoForEncontrada() {
        Long ordemServicoId = 99L;

        when(ordemServicoRepository.buscarPorId(ordemServicoId))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> useCase.executar(MotivoErro.ORDEM_SERVICO_NAO_ENCONTRADA, ordemServicoId));

        verify(ordemServicoRepository, never()).salvar(any());
        verify(producer, never()).comunicarFalha(any());
    }
}