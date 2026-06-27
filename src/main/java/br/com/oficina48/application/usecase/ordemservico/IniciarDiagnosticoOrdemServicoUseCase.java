package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.springframework.stereotype.Service;

@Service
public class IniciarDiagnosticoOrdemServicoUseCase {

    private final OrdemServicoRepository repository;

    public IniciarDiagnosticoOrdemServicoUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    public void executar(OrdemServico ordemServico) {

        ordemServico.iniciarDiagnostico();

        this.repository.salvar(ordemServico);
    }
}