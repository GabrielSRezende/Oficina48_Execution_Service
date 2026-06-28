package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.transaction.annotation.Transactional;

public class FinalizarDiagnosticoUseCase {

    private final OrdemServicoRepository ordemServicoRepository;
    private final SqsProducer producer;

    public FinalizarDiagnosticoUseCase(OrdemServicoRepository ordemServicoRepository, SqsProducer producer) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.producer = producer;
    }

    @Transactional
    public void executar(Long ordemServicoId) {

        final var ordemServico = this.ordemServicoRepository.buscarPorId(ordemServicoId)
                .orElseThrow(() -> new EntityNotFoundException("Ordem de serviço com id [%s] não encontrado", ordemServicoId));

        ordemServico.finalizarDiagnostico();

        ordemServicoRepository.salvar(ordemServico);

        this.producer.enviarDiagnosticoFinalizado(
                new DiagnosticoFinalizadoEvent(ordemServico)
        );
    }
}