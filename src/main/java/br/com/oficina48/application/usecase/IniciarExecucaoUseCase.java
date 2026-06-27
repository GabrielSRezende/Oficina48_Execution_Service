package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.springframework.transaction.annotation.Transactional;

public class IniciarExecucaoUseCase {

    private final OrdemServicoRepository repository;

    public IniciarExecucaoUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void executar(Long ordemServicoId) {

        OrdemServico ordemServico = repository.buscarPorId(ordemServicoId)
                .orElseThrow(() ->
                        new RuntimeException("OS não encontrada."));

        ordemServico.iniciarExecucao();

        repository.salvar(ordemServico);
    }
}