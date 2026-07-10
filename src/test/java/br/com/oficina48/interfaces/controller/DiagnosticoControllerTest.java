package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.ComunicarErroRequest;
import br.com.oficina48.application.dto.FinalizarDiagnosticoRequest;
import br.com.oficina48.application.usecase.ComunicarFalhaUseCase;
import br.com.oficina48.application.usecase.FinalizarDiagnosticoUseCase;
import br.com.oficina48.domain.enums.MotivoErro;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

class DiagnosticoControllerTest {

    @Test
    void deveDelegarFinalizacaoParaUseCase() {
        FakeFinalizarUseCase useCase = new FakeFinalizarUseCase();
        FakeFalhaUseCase falhaUseCase = new FakeFalhaUseCase();
        DiagnosticoController controller = new DiagnosticoController(useCase, falhaUseCase);

        String insumoId = ObjectId.get().toHexString();
        String pecaId = ObjectId.get().toHexString();
        String servicoId = ObjectId.get().toHexString();

        FinalizarDiagnosticoRequest request = new FinalizarDiagnosticoRequest(
                List.of(new FinalizarDiagnosticoRequest.ItemFinalizacaoRequest(insumoId, "Insumo", new BigDecimal("10.00"), 1)),
                List.of(new FinalizarDiagnosticoRequest.ItemFinalizacaoRequest(pecaId, "Peca", new BigDecimal("20.00"), 1)),
                List.of(new FinalizarDiagnosticoRequest.ItemFinalizacaoRequest(servicoId, "Servico", new BigDecimal("30.00"), 1))
        );

        controller.finalizar(99L, request);

        assert useCase.ordemServicoId == 99L;
        assert useCase.insumos.equals(List.of(new br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent(insumoId, "Insumo", new BigDecimal("10.00"), 1)));
        assert useCase.pecas.equals(List.of(new br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent(pecaId, "Peca", new BigDecimal("20.00"), 1)));
        assert useCase.servicos.equals(List.of(new br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent(servicoId, "Servico", new BigDecimal("30.00"), 1)));
    }

    @Test
    void deveDelegarFalhaParaUseCase() {
        FakeFinalizarUseCase useCase = new FakeFinalizarUseCase();
        FakeFalhaUseCase falhaUseCase = new FakeFalhaUseCase();
        DiagnosticoController controller = new DiagnosticoController(useCase, falhaUseCase);

        controller.comunicarErro(new ComunicarErroRequest(MotivoErro.DIAGNOSTICO_REJEITADO_PELO_CLIENTE, "ERRO_TESTE"), 42L);

        assert falhaUseCase.motivoErro == MotivoErro.DIAGNOSTICO_REJEITADO_PELO_CLIENTE;
        assert falhaUseCase.ordemServicoId == 42L;
    }

    private static class FakeFinalizarUseCase extends FinalizarDiagnosticoUseCase {
        private Long ordemServicoId;
        private java.util.List<br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent> insumos;
        private java.util.List<br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent> pecas;
        private java.util.List<br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent> servicos;

        private FakeFinalizarUseCase() {
            super(null, null);
        }

        @Override
        public void executar(Long ordemServicoId, java.util.List<br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent> insumos, java.util.List<br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent> pecas, java.util.List<br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent> servicos) {
            this.ordemServicoId = ordemServicoId;
            this.insumos = insumos;
            this.pecas = pecas;
            this.servicos = servicos;
        }
    }

    private static class FakeFalhaUseCase extends ComunicarFalhaUseCase {
        private MotivoErro motivoErro;
        private Long ordemServicoId;

        private FakeFalhaUseCase() {
            super(null, null);
        }

        @Override
        public void executar(MotivoErro motivoErro, Long ordemServicoId) {
            this.motivoErro = motivoErro;
            this.ordemServicoId = ordemServicoId;
        }
    }
}
