package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.database.mongo.OrdemServicoDocument;
import br.com.oficina48.infrastructure.repository.mongo.OrdemServicoMongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class OrdemServicoRepositoryImpl implements OrdemServicoRepository {

    private final OrdemServicoMongoRepository mongoRepo;

    // Você pode continuar usando seu Mapper aqui se preferir converter de Model para Document/Entity
    public OrdemServicoRepositoryImpl(OrdemServicoMongoRepository mongoRepo) {
        this.mongoRepo = mongoRepo;
    }

    @Override
    public OrdemServico salvar(OrdemServico ordemServico) {
        // Converte o modelo rico para o documento aceito pelo MongoDB
        OrdemServicoDocument document = new OrdemServicoDocument(ordemServico);
        OrdemServicoDocument saved = mongoRepo.save(document);
        return saved.toDomain();
    }

    @Override
    public Optional<OrdemServico> buscarPorId(Long id) {
        return mongoRepo.findById(id)
                .map(OrdemServicoDocument::toDomain);
    }
}