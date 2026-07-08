package br.com.oficina48.infrastructure.repository.mongo;

import br.com.oficina48.infrastructure.entity.OrdemServicoEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OrdemServicoMongoRepository
        extends MongoRepository<OrdemServicoEntity, Long> {

    Optional<OrdemServicoEntity> findByOrdemServicoId(Long ordemServicoId);

    Optional<OrdemServicoEntity> findBySagaId(String sagaId);
}
