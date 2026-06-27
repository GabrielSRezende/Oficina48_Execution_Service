package br.com.oficina48.infrastructure.repository.jpa;

import br.com.oficina48.infrastructure.database.mongo.OrdemServicoDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdemServicoMongoRepository extends MongoRepository<OrdemServicoDocument, Long> {
}