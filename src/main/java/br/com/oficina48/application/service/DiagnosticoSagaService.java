package br.com.oficina48.application.service;

import br.com.oficina48.application.model.DiagnosticoResultado;
import br.com.oficina48.domain.saga.DiagnosticoSaga;
import br.com.oficina48.domain.saga.DiagnosticoSagaRepository;
import br.com.oficina48.domain.saga.DiagnosticoSagaStatus;
import br.com.oficina48.infrastructure.http.OsServiceClient;
import br.com.oficina48.infrastructure.http.dto.DiagnosticoResultadoCallbackRequest;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.publisher.DiagnosticoSagaPublisher;
import br.com.oficina48.infrastructure.properties.SagaCallbackRetryProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DiagnosticoSagaService {

    private static final Logger log = LoggerFactory.getLogger(DiagnosticoSagaService.class);

    private final DiagnosticoSagaRepository diagnosticoSagaRepository;
    private final DiagnosticoService diagnosticoService;
    private final OsServiceClient osServiceClient;
    private final DiagnosticoSagaPublisher diagnosticoSagaPublisher;
    private final SagaCallbackRetryProperties callbackRetryProperties;
    private final Clock clock;

    public DiagnosticoSagaService(
            DiagnosticoSagaRepository diagnosticoSagaRepository,
            DiagnosticoService diagnosticoService,
            OsServiceClient osServiceClient,
            DiagnosticoSagaPublisher diagnosticoSagaPublisher,
            SagaCallbackRetryProperties callbackRetryProperties,
            Clock clock
    ) {
        this.diagnosticoSagaRepository = diagnosticoSagaRepository;
        this.diagnosticoService = diagnosticoService;
        this.osServiceClient = osServiceClient;
        this.diagnosticoSagaPublisher = diagnosticoSagaPublisher;
        this.callbackRetryProperties = callbackRetryProperties;
        this.clock = clock;
    }

    public void processarSolicitacao(DiagnosticoSolicitadoEvent event) {
        Optional<DiagnosticoSaga> existingSaga = diagnosticoSagaRepository.findByOrdemServicoId(event.ordemServicoId());
        if (existingSaga.isPresent()) {
            tratarDuplicidade(existingSaga.get());
            return;
        }

        Instant now = Instant.now(clock);
        DiagnosticoSaga saga = DiagnosticoSaga.nova(UUID.randomUUID().toString(), event, now);
        diagnosticoSagaRepository.save(saga);
        executarDiagnostico(saga);
    }

    public void reprocessarCallbacksPendentes() {
        List<DiagnosticoSaga> sagasPendentes =
                diagnosticoSagaRepository.findTop50ByStatusOrderByUpdatedAtAsc(DiagnosticoSagaStatus.CALLBACK_PENDENTE);

        for (DiagnosticoSaga saga : sagasPendentes) {
            tentarEnviarResultado(saga);
        }
    }

    private void executarDiagnostico(DiagnosticoSaga saga) {
        saga.marcarEmProcessamento(Instant.now(clock));
        diagnosticoSagaRepository.save(saga);

        try {
            DiagnosticoResultado resultado = diagnosticoService.executar(saga.getSolicitacaoOriginal());
            saga.registrarResultado(
                    resultado.servicos(),
                    resultado.pecas(),
                    resultado.insumos(),
                    resultado.observacao(),
                    Instant.now(clock)
            );
            diagnosticoSagaRepository.save(saga);
            tentarEnviarResultado(saga);
        } catch (DiagnosticoNegocioException ex) {
            registrarFalhaFinal(saga, DiagnosticoSagaStatus.FALHA_NEGOCIO, ex.getMessage());
        } catch (RuntimeException ex) {
            registrarFalhaFinal(saga, DiagnosticoSagaStatus.FALHA_TECNICA, ex.getMessage());
        }
    }

    private void tentarEnviarResultado(DiagnosticoSaga saga) {
        try {
            osServiceClient.enviarResultado(DiagnosticoResultadoCallbackRequest.from(saga));
            saga.marcarConcluida(Instant.now(clock));
            diagnosticoSagaRepository.save(saga);
            diagnosticoSagaPublisher.publicarConclusao(saga);
        } catch (RuntimeException ex) {
            registrarFalhaCallback(saga, ex);
        }
    }

    private void registrarFalhaCallback(DiagnosticoSaga saga, RuntimeException ex) {
        Instant now = Instant.now(clock);
        saga.registrarFalhaCallback(ex.getMessage(), now);

        if (saga.getCallbackTentativas() >= callbackRetryProperties.maxAttempts()) {
            diagnosticoSagaRepository.save(saga);
            registrarFalhaFinal(
                    saga,
                    DiagnosticoSagaStatus.FALHA_TECNICA,
                    "Limite de tentativas do callback HTTP excedido: " + ex.getMessage()
            );
            return;
        }

        diagnosticoSagaRepository.save(saga);
        log.warn(
                "Callback pendente para ordemServicoId={}, sagaId={}, tentativas={}",
                saga.getOrdemServicoId(),
                saga.getSagaId(),
                saga.getCallbackTentativas()
        );
    }

    private void registrarFalhaFinal(DiagnosticoSaga saga, DiagnosticoSagaStatus status, String motivo) {
        saga.marcarFalha(status, motivo, Instant.now(clock));
        diagnosticoSagaRepository.save(saga);
        diagnosticoSagaPublisher.publicarFalha(saga, motivo);
    }

    private void tratarDuplicidade(DiagnosticoSaga saga) {
        log.info(
                "Mensagem duplicada ignorada: ordemServicoId={}, sagaId={}, status={}",
                saga.getOrdemServicoId(),
                saga.getSagaId(),
                saga.getStatus()
        );
    }
}
