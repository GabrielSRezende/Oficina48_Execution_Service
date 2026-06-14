package br.com.oficina48.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.oficina48.application.model.DiagnosticoResultado;
import br.com.oficina48.domain.saga.DiagnosticoSaga;
import br.com.oficina48.domain.saga.DiagnosticoSagaRepository;
import br.com.oficina48.domain.saga.DiagnosticoSagaStatus;
import br.com.oficina48.infrastructure.http.OsServiceClient;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.InsumoEvent;
import br.com.oficina48.infrastructure.messaging.event.PecaEvent;
import br.com.oficina48.infrastructure.messaging.event.ServicoEvent;
import br.com.oficina48.infrastructure.messaging.publisher.DiagnosticoSagaPublisher;
import br.com.oficina48.infrastructure.properties.SagaCallbackRetryProperties;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DiagnosticoSagaServiceTest {

    @Mock
    private DiagnosticoSagaRepository diagnosticoSagaRepository;

    @Mock
    private DiagnosticoService diagnosticoService;

    @Mock
    private OsServiceClient osServiceClient;

    @Mock
    private DiagnosticoSagaPublisher diagnosticoSagaPublisher;

    private DiagnosticoSagaService diagnosticoSagaService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-14T12:00:00Z"), ZoneOffset.UTC);
        SagaCallbackRetryProperties retryProperties = new SagaCallbackRetryProperties(30000, 10000, 3);

        diagnosticoSagaService = new DiagnosticoSagaService(
                diagnosticoSagaRepository,
                diagnosticoService,
                osServiceClient,
                diagnosticoSagaPublisher,
                retryProperties,
                clock
        );

        when(diagnosticoSagaRepository.save(any(DiagnosticoSaga.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void deveProcessarSolicitacaoEConcluirSagaQuandoCallbackForBemSucedido() {
        DiagnosticoSolicitadoEvent event = criarEvento();
        when(diagnosticoSagaRepository.findByOrdemServicoId(event.ordemServicoId())).thenReturn(Optional.empty());
        when(diagnosticoService.executar(event)).thenReturn(criarResultado());

        diagnosticoSagaService.processarSolicitacao(event);

        ArgumentCaptor<DiagnosticoSaga> captor = ArgumentCaptor.forClass(DiagnosticoSaga.class);
        verify(diagnosticoSagaRepository, org.mockito.Mockito.atLeast(1)).save(captor.capture());
        DiagnosticoSaga ultimaSaga = captor.getValue();

        assertThat(ultimaSaga.getStatus()).isEqualTo(DiagnosticoSagaStatus.CONCLUIDO);
        assertThat(ultimaSaga.getServicos()).hasSize(1);
        verify(osServiceClient).enviarResultado(any());
        verify(diagnosticoSagaPublisher).publicarConclusao(any(DiagnosticoSaga.class));
        verify(diagnosticoSagaPublisher, never()).publicarFalha(any(DiagnosticoSaga.class), any());
    }

    @Test
    void deveMarcarCallbackComoPendenteQuandoHttpFalhar() {
        DiagnosticoSolicitadoEvent event = criarEvento();
        when(diagnosticoSagaRepository.findByOrdemServicoId(event.ordemServicoId())).thenReturn(Optional.empty());
        when(diagnosticoService.executar(event)).thenReturn(criarResultado());
        org.mockito.Mockito.doThrow(new RuntimeException("os_service indisponivel"))
                .when(osServiceClient)
                .enviarResultado(any());

        diagnosticoSagaService.processarSolicitacao(event);

        ArgumentCaptor<DiagnosticoSaga> captor = ArgumentCaptor.forClass(DiagnosticoSaga.class);
        verify(diagnosticoSagaRepository, org.mockito.Mockito.atLeast(1)).save(captor.capture());
        DiagnosticoSaga ultimaSaga = captor.getValue();

        assertThat(ultimaSaga.getStatus()).isEqualTo(DiagnosticoSagaStatus.CALLBACK_PENDENTE);
        assertThat(ultimaSaga.getCallbackTentativas()).isEqualTo(1);
        verify(diagnosticoSagaPublisher, never()).publicarConclusao(any(DiagnosticoSaga.class));
    }

    @Test
    void devePublicarFalhaQuandoDiagnosticoLancarErroDeNegocio() {
        DiagnosticoSolicitadoEvent event = criarEvento();
        when(diagnosticoSagaRepository.findByOrdemServicoId(event.ordemServicoId())).thenReturn(Optional.empty());
        when(diagnosticoService.executar(event)).thenThrow(new DiagnosticoNegocioException("veiculo sem dados"));

        diagnosticoSagaService.processarSolicitacao(event);

        ArgumentCaptor<DiagnosticoSaga> captor = ArgumentCaptor.forClass(DiagnosticoSaga.class);
        verify(diagnosticoSagaRepository, org.mockito.Mockito.atLeast(1)).save(captor.capture());
        DiagnosticoSaga ultimaSaga = captor.getValue();

        assertThat(ultimaSaga.getStatus()).isEqualTo(DiagnosticoSagaStatus.FALHA_NEGOCIO);
        verify(diagnosticoSagaPublisher).publicarFalha(any(DiagnosticoSaga.class), any());
        verify(osServiceClient, never()).enviarResultado(any());
    }

    @Test
    void deveReprocessarCallbackPendenteComSucesso() {
        DiagnosticoSaga saga = DiagnosticoSaga.nova("saga-1", criarEvento(), Instant.parse("2026-06-14T12:00:00Z"));
        saga.registrarResultado(
                List.of(new ServicoEvent(1L, "Alinhamento", 1)),
                List.of(new PecaEvent(2L, "Filtro", 1)),
                List.of(new InsumoEvent(3L, "Oleo", BigDecimal.ONE)),
                "Diagnostico pronto",
                Instant.parse("2026-06-14T12:05:00Z")
        );
        saga.registrarFalhaCallback("timeout", Instant.parse("2026-06-14T12:06:00Z"));

        when(diagnosticoSagaRepository.findTop50ByStatusOrderByUpdatedAtAsc(DiagnosticoSagaStatus.CALLBACK_PENDENTE))
                .thenReturn(List.of(saga));

        diagnosticoSagaService.reprocessarCallbacksPendentes();

        verify(osServiceClient).enviarResultado(any());
        verify(diagnosticoSagaPublisher).publicarConclusao(any(DiagnosticoSaga.class));
    }

    @Test
    void deveIgnorarDuplicidadeQuandoSagaJaExistir() {
        DiagnosticoSolicitadoEvent event = criarEvento();
        DiagnosticoSaga saga = DiagnosticoSaga.nova("saga-duplicada", event, Instant.parse("2026-06-14T12:00:00Z"));
        saga.marcarConcluida(Instant.parse("2026-06-14T12:10:00Z"));
        when(diagnosticoSagaRepository.findByOrdemServicoId(event.ordemServicoId())).thenReturn(Optional.of(saga));

        diagnosticoSagaService.processarSolicitacao(event);

        verify(diagnosticoService, never()).executar(any());
        verify(osServiceClient, never()).enviarResultado(any());
    }

    private DiagnosticoSolicitadoEvent criarEvento() {
        return new DiagnosticoSolicitadoEvent(
                10L,
                20L,
                "ABC1D23",
                "Fiat Uno",
                List.of(new ServicoEvent(1L, "Alinhamento", 1)),
                List.of(new PecaEvent(2L, "Filtro", 1)),
                List.of(new InsumoEvent(3L, "Oleo", BigDecimal.ONE))
        );
    }

    private DiagnosticoResultado criarResultado() {
        return new DiagnosticoResultado(
                List.of(new ServicoEvent(1L, "Alinhamento", 1)),
                List.of(new PecaEvent(2L, "Filtro", 1)),
                List.of(new InsumoEvent(3L, "Oleo", BigDecimal.ONE)),
                "Diagnostico pronto"
        );
    }
}
