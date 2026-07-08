package br.com.oficina48.domain.saga;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DiagnosticoSagaRepository extends MongoRepository<DiagnosticoSaga, String> {

    Optional<DiagnosticoSaga> findByOrdemServicoId(Long ordemServicoId);

    Optional<DiagnosticoSaga> findBySagaId(String sagaId);

    List<DiagnosticoSaga> findTop50ByStatusOrderByUpdatedAtAsc(DiagnosticoSagaStatus status);
}
