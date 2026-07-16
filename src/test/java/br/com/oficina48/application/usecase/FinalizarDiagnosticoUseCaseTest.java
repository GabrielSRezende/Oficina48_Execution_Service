package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.SqsProducer;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinalizarDiagnosticoUseCaseTest {

    @Mock
    private OrdemServicoRepository ordemServicoRepository;

    @Mock
    private SqsProducer producer;

    @InjectMocks
    private FinalizarDiagnosticoUseCase useCase;

    @Test
    void deveFinalizarOSEPublicarEventoComItens() {
        Long ordemServicoId = 10L;

        OrdemServico ordemServico = new OrdemServico(new DiagnosticoSolicitadoEvent(
                "saga-1",
                LocalDateTime.now(),
                ordemServicoId,
                20L
        ));

        List<DiagnosticoItemEvent> insumos = List.of(
                new DiagnosticoItemEvent(
                        ObjectId.get().toHexString(),
                        "Insumo",
                        new BigDecimal("10.00"),
                        1
                )
        );

        List<DiagnosticoItemEvent> pecas = List.of(
                new DiagnosticoItemEvent(
                        ObjectId.get().toHexString(),
                        "Peca",
                        new BigDecimal("20.00"),
                        1
                )
        );

        List<DiagnosticoItemEvent> servicos = List.of(
                new DiagnosticoItemEvent(
                        ObjectId.get().toHexString(),
                        "Servico",
                        new BigDecimal("30.00"),
                        1
                )
        );

        when(ordemServicoRepository.buscarPorId(ordemServicoId))
                .thenReturn(Optional.of(ordemServico));

        when(ordemServicoRepository.salvar(ordemServico))
                .thenReturn(ordemServico);

        useCase.executar(ordemServicoId, insumos, pecas, servicos);

        ArgumentCaptor<DiagnosticoFinalizadoEvent> eventoCaptor =
                ArgumentCaptor.forClass(DiagnosticoFinalizadoEvent.class);

        verify(ordemServicoRepository).buscarPorId(ordemServicoId);
        verify(ordemServicoRepository).salvar(ordemServico);
        verify(producer).enviarDiagnosticoFinalizado(eventoCaptor.capture());

        DiagnosticoFinalizadoEvent evento = eventoCaptor.getValue();

        assertEquals("saga-1", evento.sagaId());
        assertEquals(ordemServicoId, evento.ordemServicoId());
        assertEquals(StatusOrdemServico.FINALIZADA, evento.status());
        assertEquals(insumos, evento.insumos());
        assertEquals(pecas, evento.pecas());
        assertEquals(servicos, evento.servicos());

        assertEquals(StatusOrdemServico.FINALIZADA, ordemServico.getStatus());
        assertNotNull(evento.occurredAt());
    }

    @Test
    void deveLancarExcecaoQuandoOrdemServicoNaoForEncontrada() {
        Long ordemServicoId = 99L;

        List<DiagnosticoItemEvent> insumos = List.of();
        List<DiagnosticoItemEvent> pecas = List.of();
        List<DiagnosticoItemEvent> servicos = List.of();

        when(ordemServicoRepository.buscarPorId(ordemServicoId))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () ->
                useCase.executar(ordemServicoId, insumos, pecas, servicos)
        );

        verify(ordemServicoRepository).buscarPorId(ordemServicoId);
        verify(ordemServicoRepository, never()).salvar(any());
        verify(producer, never()).enviarDiagnosticoFinalizado(any());
    }

    @Test
    void devePropagarExcecaoQuandoProducerFalhar() {
        Long ordemServicoId = 10L;

        OrdemServico ordemServico = new OrdemServico(new DiagnosticoSolicitadoEvent(
                "saga-1",
                LocalDateTime.now(),
                ordemServicoId,
                20L
        ));

        List<DiagnosticoItemEvent> insumos = List.of();
        List<DiagnosticoItemEvent> pecas = List.of();
        List<DiagnosticoItemEvent> servicos = List.of();

        when(ordemServicoRepository.buscarPorId(ordemServicoId))
                .thenReturn(Optional.of(ordemServico));

        when(ordemServicoRepository.salvar(ordemServico))
                .thenReturn(ordemServico);

        doThrow(new RuntimeException("Erro ao publicar evento"))
                .when(producer)
                .enviarDiagnosticoFinalizado(any(DiagnosticoFinalizadoEvent.class));

        assertThrows(RuntimeException.class, () ->
                useCase.executar(ordemServicoId, insumos, pecas, servicos)
        );

        verify(ordemServicoRepository).buscarPorId(ordemServicoId);
        verify(ordemServicoRepository).salvar(ordemServico);
        verify(producer).enviarDiagnosticoFinalizado(any(DiagnosticoFinalizadoEvent.class));
        assertEquals(StatusOrdemServico.FINALIZADA, ordemServico.getStatus());
    }
}