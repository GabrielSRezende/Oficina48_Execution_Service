package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.IniciarExecucaoOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import br.com.oficina48.infrastructure.repository.OrdemServicoRepositoryImpl;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static br.com.oficina48.domain.enums.StatusOrdemServico.EM_EXECUCAO;

@Component
public class ExecucaoSolicitadaConsumer {

    private final OrdemServicoRepositoryImpl mongoRepository;
    private final SqsProducer producer;

    public ExecucaoSolicitadaConsumer(OrdemServicoRepositoryImpl mongoRepository, SqsProducer producer) {
        this.mongoRepository = mongoRepository;
        this.producer = producer;
    }

    @SqsListener("execucao-solicitada")
    public void receber(ExecucaoSolicitadaEvent evento) {
        mongoRepository.buscarPorId(evento.ordemServicoId()).ifPresent(doc -> {
            doc.setStatus(EM_EXECUCAO);
            doc.setDataUltimaAlteracao(LocalDateTime.now());
            mongoRepository.salvar(doc);
        });

        this.producer.enviarExecucaoFinalizada(
                new ExecucaoFinalizadaEvent(evento.ordemServicoId())
        );
    }
}