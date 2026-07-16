package br.com.oficina48.domain.repository;

import br.com.oficina48.domain.model.OrdemServico;

import java.util.Optional;

public interface OrdemServicoRepository {

    OrdemServico salvar(OrdemServico ordemServico);

    Optional<OrdemServico> buscarPorId(Long ordemServicoId);

    Optional<OrdemServico> buscarPorSagaId(String sagaId);
}
