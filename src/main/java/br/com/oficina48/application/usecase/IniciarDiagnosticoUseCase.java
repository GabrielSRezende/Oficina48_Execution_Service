package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import org.springframework.transaction.annotation.Transactional;

public class IniciarDiagnosticoUseCase {

    private final OrdemServicoRepository repository;

    public IniciarDiagnosticoUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void executar(DiagnosticoSolicitadoEvent evento) {

        OrdemServico ordemServico = new OrdemServico(evento);

        ordemServico.setOrdemServicoId(evento.ordemServicoId());

        ordemServico.iniciarDiagnostico();

        repository.salvar(ordemServico);
    }
}