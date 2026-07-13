package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoReprovadoEvent;
import org.springframework.transaction.annotation.Transactional;

public class CancelarOrdemServicoUseCase {

    private final OrdemServicoRepository repository;

    public CancelarOrdemServicoUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void executar(OrcamentoReprovadoEvent evento) {

        OrdemServico ordemServico = repository.buscarPorId(evento.ordemServicoId()).orElseThrow(() ->
                new RuntimeException("OS não encontrada."));
        ordemServico.cancelarOrdemServico();
        repository.salvar(ordemServico);
    }
}