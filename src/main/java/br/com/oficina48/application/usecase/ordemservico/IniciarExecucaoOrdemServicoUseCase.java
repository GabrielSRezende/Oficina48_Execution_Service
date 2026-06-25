package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.time.Duration;
import java.time.LocalDateTime;

public class IniciarExecucaoOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(IniciarExecucaoOrdemServicoUseCase.class);

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final OrdemServicoRepository repository;
    private final SqsProducer sqsProducer; // 1. Adicione o producer

    public IniciarExecucaoOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) { // 2. Injete no construtor
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.sqsProducer = sqsProducer;
    }

    public void executar(Long id) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(id);
        StatusOrdemServico statusAnterior = os.getStatus();

        LocalDateTime entradaNoStatus = os.getDataUltimaAlteracao() != null
                ? os.getDataUltimaAlteracao()
                : os.getDataAbertura();

        os.iniciarExecucao();
        repository.salvar(os);

        // 3. Dispare o evento para a fila "execucao-solicitada"
        sqsProducer.enviarExecucaoSolicitada(
                new ExecucaoSolicitadaEvent(os.getId())
        );

        long duracaoMs = Duration.between(entradaNoStatus, LocalDateTime.now()).toMillis();

        MDC.put("ordemId", String.valueOf(os.getId()));
        MDC.put("statusAnterior", statusAnterior.name());
        MDC.put("status", os.getStatus().name());
        MDC.put("duracaoMs", String.valueOf(duracaoMs));
        log.info("ordem_status_alterado");
        MDC.clear();
    }
}
