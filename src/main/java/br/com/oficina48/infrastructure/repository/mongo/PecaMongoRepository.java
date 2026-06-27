package br.com.oficina48.infrastructure.repository.mongo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import br.com.oficina48.infrastructure.entity.PecaEntity;

@Repository
public interface PecaMongoRepository extends MongoRepository<PecaEntity, Long> {

    @Query("{ 'deletedAt': null }")
    List<PecaEntity> findAllByDeletedAtIsNull();

    @Query("{ 'nome': ?0, 'deletedAt': null }")
    boolean existsByNomeAndDeletedAtIsNull(String nome);

    @Query("{ '_id': ?0, 'deletedAt': null }")
    Optional<PecaEntity> findByIdAndDeletedAtIsNull(Long id);

    @Query("{ 'nome': ?0, 'deletedAt': null }")
    Optional<PecaEntity> findByNomeAndDeletedAtIsNull(String nome);

    @Query("{ 'codigoFabricante': ?0, 'deletedAt': null }")
    List<PecaEntity> findByCodigoFabricanteAndDeletedAtIsNull(String codigo);
}