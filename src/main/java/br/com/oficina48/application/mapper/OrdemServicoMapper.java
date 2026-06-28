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
        entity.setDataInicio(model.getDataInicio());
        entity.setSagaId(model.getSagaId());

        return entity;
    }

    public static OrdemServico toModel(OrdemServicoEntity entity) {

        OrdemServico model = new OrdemServico();

        model.setOrdemServicoId(entity.getOrdemServicoId());

        model.setSagaId(entity.getSagaId());

        switch (entity.getStatus()) {
            case EM_DIAGNOSTICO -> model.iniciarDiagnostico();
            case EM_EXECUCAO -> model.iniciarExecucao();
            case FINALIZADA -> {
                model.iniciarDiagnostico();
                model.finalizarDiagnostico();
            }
        }

        return model;
    }
}