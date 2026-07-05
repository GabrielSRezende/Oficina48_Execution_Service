package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.enums.MotivoErro;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.domain.saga.DiagnosticoSagaRepository;
import br.com.oficina48.infrastructure.messaging.event.ComunicarFalhaEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.transaction.annotation.Transactional;

public class IniciarExecucaoUseCase {

    private final OrdemServicoRepository repository;
    private final DiagnosticoSagaRepository diagnosticoSagaRepository;
    private final SqsProducer producer;

    public IniciarExecucaoUseCase(OrdemServicoRepository repository) {
        this(repository, null, null);
    }

    public IniciarExecucaoUseCase(
            OrdemServicoRepository repository,
            DiagnosticoSagaRepository diagnosticoSagaRepository,
            SqsProducer producer
    ) {
        this.repository = repository;
        this.diagnosticoSagaRepository = diagnosticoSagaRepository;
        this.producer = producer;
    }

    @Transactional
    public void executar(Long ordemServicoId) {

        OrdemServico ordemServico = repository.buscarPorId(ordemServicoId)
                .orElseThrow(() ->
                        new RuntimeException("OS não encontrada."));

        ordemServico.iniciarExecucao();

        repository.salvar(ordemServico);
    }

    @Transactional
    public void executar(ExecucaoSolicitadaEvent evento) {
        if (diagnosticoSagaRepository != null
                && diagnosticoSagaRepository.findBySagaId(evento.sagaId()).isEmpty()) {
            comunicarFalha(evento.ordemServicoId(), evento.sagaId());
            return;
        }

        OrdemServico ordemServico = repository.buscarPorId(evento.ordemServicoId())
                .orElse(null);

        if (ordemServico == null) {
            comunicarFalha(evento.ordemServicoId(), evento.sagaId());
            return;
        }

        if (ordemServico.getSagaId() == null || !ordemServico.getSagaId().equals(evento.sagaId())) {
            comunicarFalha(evento.ordemServicoId(), evento.sagaId());
            return;
        }

        ordemServico.iniciarExecucao();

        repository.salvar(ordemServico);
    }

    private void comunicarFalha(Long ordemServicoId, String sagaId) {
        if (producer == null) {
            return;
        }

        producer.comunicarFalha(
                new ComunicarFalhaEvent(
                        ordemServicoId,
                        sagaId,
                        MotivoErro.SAGA_INVALIDA_OU_OBSOLETA
                )
        );
    }
}
