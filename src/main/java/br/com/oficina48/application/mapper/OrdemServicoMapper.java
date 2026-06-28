package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.infrastructure.entity.OrdemServicoEntity;

public class OrdemServicoMapper {

    private OrdemServicoMapper() {
    }

    public static OrdemServicoEntity toEntity(OrdemServico model) {

        OrdemServicoEntity entity = new OrdemServicoEntity();

        entity.setOrdemServicoId(model.getOrdemServicoId());
        entity.setStatus(model.getStatus());
        entity.setOccurredAt(model.getOccurredAt());
        entity.setSagaId(model.getSagaId());
        entity.setMotivoErro(model.getMotivoErro());

        return entity;
    }

    public static OrdemServico toModel(OrdemServicoEntity entity) {
        final var os = new OrdemServico(entity);
        switch (entity.getStatus()) {
            case EM_DIAGNOSTICO -> os.iniciarDiagnostico();
            case EM_EXECUCAO -> os.iniciarExecucao();
            case FINALIZADA -> {
                os.iniciarDiagnostico();
                os.finalizarDiagnostico();
            }
        }
        return os;
    }
}