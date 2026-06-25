package br.com.oficina48.infrastructure.repository.mongo;

import br.com.oficina48.infrastructure.database.mongo.OrdemServicoDocument; // Se criar uma classe separada para o Documento Mongo
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdemServicoMongoRepository extends MongoRepository<OrdemServicoDocument, Long> {
}