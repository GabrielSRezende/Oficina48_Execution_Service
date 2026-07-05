package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

public class IniciarDiagnosticoUseCase {

    private final OrdemServicoRepository repository;
    private static final Logger log = LoggerFactory.getLogger(IniciarDiagnosticoUseCase.class);

    public IniciarDiagnosticoUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void executar(Long ordemServicoId) {

        log.info("ordem-execucao");

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setOrdemServicoId(ordemServicoId);

        ordemServico.iniciarDiagnostico();

        repository.salvar(ordemServico);
    }
}