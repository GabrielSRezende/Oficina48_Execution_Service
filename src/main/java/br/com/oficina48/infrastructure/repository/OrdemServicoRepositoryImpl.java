package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.application.mapper.OrdemServicoMapper;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.repository.mongo.OrdemServicoMongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class OrdemServicoRepositoryImpl implements OrdemServicoRepository {

    private final OrdemServicoMongoRepository repository;

    public OrdemServicoRepositoryImpl(OrdemServicoMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public OrdemServico salvar(OrdemServico ordemServico) {

        return OrdemServicoMapper.toModel(
                repository.save(
                        OrdemServicoMapper.toEntity(ordemServico)
                )
        );
    }

    @Override
    public Optional<OrdemServico> buscarPorId(Long ordemServicoId) {

        return repository.findByOrdemServicoId(ordemServicoId)
                .map(OrdemServicoMapper::toModel);
    }

    @Override
    public Optional<OrdemServico> buscarPorSagaId(String sagaId) {
        return repository.findBySagaId(sagaId)
                .map(OrdemServicoMapper::toModel);
    }
}
