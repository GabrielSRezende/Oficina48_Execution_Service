package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.enums.MotivoErro;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import br.com.oficina48.infrastructure.messaging.event.ComunicarFalhaEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.transaction.annotation.Transactional;

public class ComunicarFalhaUseCase {

    private final OrdemServicoRepository ordemServicoRepository;
    private final SqsProducer producer;

    public ComunicarFalhaUseCase(OrdemServicoRepository ordemServicoRepository, SqsProducer producer) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.producer = producer;
    }

    @Transactional
    public void executar(MotivoErro motivoErro, Long ordemServicoId) {

        final var ordemServico = this.ordemServicoRepository.buscarPorId(ordemServicoId)
                .orElseThrow(() -> new EntityNotFoundException("Ordem de serviço com id [%s] não encontrado", ordemServicoId));

        ordemServico.adicionarErro(motivoErro);

        ordemServicoRepository.salvar(ordemServico);

        this.producer.comunicarFalha(
                new ComunicarFalhaEvent(ordemServico.getOrdemServicoId(), ordemServico.getSagaId(), motivoErro)
        );
    }
}