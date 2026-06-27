package br.com.oficina48.infrastructure.repository.mongo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import br.com.oficina48.infrastructure.entity.InsumoEntity;

@Repository
public interface InsumoMongoRepository extends MongoRepository<InsumoEntity, Long> {

    @Query("{ 'deletedAt': null }")
    List<InsumoEntity> findAllByDeletedAtIsNull();

    @Query("{ 'nome': ?0, 'deletedAt': null }")
    boolean existsByNomeAndDeletedAtIsNull(String nome);

    @Query("{ '_id': ?0, 'deletedAt': null }")
    Optional<InsumoEntity> findByIdAndDeletedAtIsNull(Long id);

    @Query("{ 'nome': ?0, 'deletedAt': null }")
    Optional<InsumoEntity> findByNomeAndDeletedAtIsNull(String nome);
}