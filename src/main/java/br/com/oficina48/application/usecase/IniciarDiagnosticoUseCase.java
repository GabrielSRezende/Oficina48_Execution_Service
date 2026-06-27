package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.springframework.transaction.annotation.Transactional;

public class IniciarDiagnosticoUseCase {

    private final OrdemServicoRepository repository;

    public IniciarDiagnosticoUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void executar(Long ordemServicoId) {

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setOrdemServicoId(ordemServicoId);

        ordemServico.iniciarDiagnostico();

        repository.salvar(ordemServico);
    }
}