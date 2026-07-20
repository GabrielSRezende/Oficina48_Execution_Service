package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.ComunicarFalhaEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.SqsProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IniciarExecucaoUseCaseTest {

    @Mock
    private OrdemServicoRepository repository;

    @Mock
    private SqsProducer producer;

    @InjectMocks
    private IniciarExecucaoUseCase useCase;

    @Test
    void deveIniciarExecucaoComSucessoPorId() {
        Long ordemServicoId = 1L;
        OrdemServico ordemServico = mock(OrdemServico.class);

        when(repository.buscarPorId(ordemServicoId)).thenReturn(Optional.of(ordemServico));

        useCase.executar(ordemServicoId);

        verify(ordemServico).iniciarExecucao();
        verify(repository).salvar(ordemServico);
    }

    @Test
    void deveLancarRuntimeExceptionQuandoOrdemServicoNaoExistirPorId() {
        Long ordemServicoId = 1L;

        when(repository.buscarPorId(ordemServicoId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> useCase.executar(ordemServicoId));

        verify(repository, never()).salvar(any());
    }

    @Test
    void deveIniciarExecucaoComSucessoPorEvento() {
        Long ordemServicoId = 1L;
        String sagaId = "saga-123";

        ExecucaoSolicitadaEvent evento = new ExecucaoSolicitadaEvent(
                sagaId,
                LocalDateTime.now(),
                ordemServicoId
        );

        OrdemServico ordemServico = mock(OrdemServico.class);

        when(repository.buscarPorSagaId(sagaId)).thenReturn(Optional.of(ordemServico));
        when(repository.buscarPorId(ordemServicoId)).thenReturn(Optional.of(ordemServico));
        when(ordemServico.getSagaId()).thenReturn(sagaId);

        useCase.executar(evento);

        verify(ordemServico).iniciarExecucao();
        verify(repository).salvar(ordemServico);
        verify(producer, never()).comunicarFalha(any());
    }

    @Test
    void deveComunicarFalhaQuandoSagaNaoExistir() {
        Long ordemServicoId = 1L;
        String sagaId = "saga-invalida";

        ExecucaoSolicitadaEvent evento = new ExecucaoSolicitadaEvent(
                sagaId,
                LocalDateTime.now(),
                ordemServicoId
        );

        when(repository.buscarPorSagaId(sagaId)).thenReturn(Optional.empty());

        useCase.executar(evento);

        ArgumentCaptor<ComunicarFalhaEvent> captor = ArgumentCaptor.forClass(ComunicarFalhaEvent.class);

        verify(producer).comunicarFalha(captor.capture());
        verify(repository, never()).salvar(any());
    }

    @Test
    void deveComunicarFalhaQuandoOrdemServicoNaoExistirNoEvento() {
        Long ordemServicoId = 1L;
        String sagaId = "saga-123";

        ExecucaoSolicitadaEvent evento = new ExecucaoSolicitadaEvent(
                sagaId,
                LocalDateTime.now(),
                ordemServicoId
        );

        OrdemServico ordemServicoSaga = mock(OrdemServico.class);

        when(repository.buscarPorSagaId(sagaId)).thenReturn(Optional.of(ordemServicoSaga));
        when(repository.buscarPorId(ordemServicoId)).thenReturn(Optional.empty());

        useCase.executar(evento);

        ArgumentCaptor<ComunicarFalhaEvent> captor = ArgumentCaptor.forClass(ComunicarFalhaEvent.class);

        verify(producer).comunicarFalha(captor.capture());
        verify(repository, never()).salvar(any());
    }

    @Test
    void deveComunicarFalhaQuandoSagaDaOrdemForDiferenteDaSagaDoEvento() {
        Long ordemServicoId = 1L;
        String sagaIdEvento = "saga-evento";
        String sagaIdOrdem = "saga-ordem";

        ExecucaoSolicitadaEvent evento = new ExecucaoSolicitadaEvent(
                sagaIdEvento,
                LocalDateTime.now(),
                ordemServicoId
        );

        OrdemServico ordemServico = mock(OrdemServico.class);

        when(repository.buscarPorSagaId(sagaIdEvento)).thenReturn(Optional.of(ordemServico));
        when(repository.buscarPorId(ordemServicoId)).thenReturn(Optional.of(ordemServico));
        when(ordemServico.getSagaId()).thenReturn(sagaIdOrdem);

        useCase.executar(evento);

        ArgumentCaptor<ComunicarFalhaEvent> captor = ArgumentCaptor.forClass(ComunicarFalhaEvent.class);

        verify(producer).comunicarFalha(captor.capture());
        verify(repository, never()).salvar(any());
    }
}