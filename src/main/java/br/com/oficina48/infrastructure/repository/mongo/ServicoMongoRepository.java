package br.com.oficina48.infrastructure.repository.mongo;

import br.com.oficina48.infrastructure.entity.ServicoEntity;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ServicoMongoRepository extends MongoRepository<ServicoEntity, Long> {

    @Query("{ 'deletedAt': null }")
    List<ServicoEntity> findAllByDeletedAtIsNull();

    @Query("{ '_id': ?0, 'deletedAt': null }")
    Optional<ServicoEntity> findByIdAndDeletedAtIsNull(Long id);
}