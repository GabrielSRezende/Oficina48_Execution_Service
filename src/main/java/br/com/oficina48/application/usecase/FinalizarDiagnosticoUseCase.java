package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.enums.MotivoErro;
import br.com.oficina48.domain.saga.DiagnosticoSagaRepository;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import br.com.oficina48.infrastructure.messaging.event.ComunicarFalhaEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class FinalizarDiagnosticoUseCase {

    private final OrdemServicoRepository ordemServicoRepository;
    private final DiagnosticoSagaRepository diagnosticoSagaRepository;
    private final SqsProducer producer;

    public FinalizarDiagnosticoUseCase(OrdemServicoRepository ordemServicoRepository, SqsProducer producer) {
        this(ordemServicoRepository, null, producer);
    }

    public FinalizarDiagnosticoUseCase(
            OrdemServicoRepository ordemServicoRepository,
            DiagnosticoSagaRepository diagnosticoSagaRepository,
            SqsProducer producer
    ) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.diagnosticoSagaRepository = diagnosticoSagaRepository;
        this.producer = producer;
    }

    @Transactional
    public void executar(
            Long ordemServicoId,
            List<DiagnosticoItemEvent> insumos,
            List<DiagnosticoItemEvent> pecas,
            List<DiagnosticoItemEvent> servicos
    ) {

        final var ordemServico = this.ordemServicoRepository.buscarPorId(ordemServicoId)
                .orElseThrow(() -> new EntityNotFoundException("Ordem de serviço com id [%s] não encontrado", ordemServicoId));

        ordemServico.finalizarDiagnostico();

        ordemServicoRepository.salvar(ordemServico);

        this.producer.enviarDiagnosticoFinalizado(
                new DiagnosticoFinalizadoEvent(ordemServico, insumos, pecas, servicos)
        );
    }

    @Transactional
    public void executar(DiagnosticoFinalizadoEvent evento) {
        if (diagnosticoSagaRepository != null
                && diagnosticoSagaRepository.findBySagaId(evento.sagaId()).isEmpty()) {
            comunicarFalhaSagaInvalida(evento.ordemServicoId(), evento.sagaId());
            return;
        }

        final var ordemServico = this.ordemServicoRepository.buscarPorId(evento.ordemServicoId());

        if (ordemServico.isEmpty()) {
            comunicarFalhaSagaInvalida(evento.ordemServicoId(), evento.sagaId());
            return;
        }

        final var os = ordemServico.get();

        if (os.getSagaId() == null || !os.getSagaId().equals(evento.sagaId())) {
            comunicarFalhaSagaInvalida(evento.ordemServicoId(), evento.sagaId());
            return;
        }

        os.finalizarDiagnostico();

        ordemServicoRepository.salvar(os);

        this.producer.enviarDiagnosticoFinalizado(
                new DiagnosticoFinalizadoEvent(
                        os,
                        evento.insumos(),
                        evento.pecas(),
                        evento.servicos()
                )
        );
    }

    private void comunicarFalhaSagaInvalida(Long ordemServicoId, String sagaId) {
        producer.comunicarFalha(
                new ComunicarFalhaEvent(
                        ordemServicoId,
                        sagaId,
                        MotivoErro.SAGA_INVALIDA_OU_OBSOLETA
                )
        );
    }
}
