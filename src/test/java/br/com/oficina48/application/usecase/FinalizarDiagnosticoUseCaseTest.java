package br.com.oficina48.application.usecase;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent;
import br.com.oficina48.infrastructure.properties.QueueProperties;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
class FinalizarDiagnosticoUseCaseTest {

    @Test
    void deveFinalizarOSEPublicarEventoComItens() {
        FakeRepository repository = new FakeRepository();
        FakeProducer producer = new FakeProducer();
        OrdemServico ordemServico = new OrdemServico(new DiagnosticoSolicitadoEvent(
                "saga-1",
                LocalDateTime.now(),
                10L,
                20L
        ));
        repository.ordemServico = ordemServico;

        FinalizarDiagnosticoUseCase useCase = new FinalizarDiagnosticoUseCase(repository, producer);

        List<DiagnosticoItemEvent> insumos = List.of(new DiagnosticoItemEvent(ObjectId.get().toHexString(), "Insumo", new BigDecimal("10.00"), 1));
        List<DiagnosticoItemEvent> pecas = List.of(new DiagnosticoItemEvent(ObjectId.get().toHexString(), "Peca", new BigDecimal("20.00"), 1));
        List<DiagnosticoItemEvent> servicos = List.of(new DiagnosticoItemEvent(ObjectId.get().toHexString(), "Servico", new BigDecimal("30.00"), 1));

        useCase.executar(10L, insumos, pecas, servicos);

        DiagnosticoFinalizadoEvent evento = producer.evento;

        assertEquals("saga-1", evento.sagaId());
        assertEquals(10L, evento.ordemServicoId());
        assertEquals(insumos, evento.insumos());
        assertEquals(pecas, evento.pecas());
        assertEquals(servicos, evento.servicos());
        assertEquals(StatusOrdemServico.FINALIZADA, ordemServico.getStatus());
        assertEquals(1, repository.salvarCalls);
        assertEquals(ordemServico, repository.ultimaOS);
    }

    private static class FakeRepository implements OrdemServicoRepository {
        private OrdemServico ordemServico;
        private OrdemServico ultimaOS;
        private int salvarCalls;

        @Override
        public java.util.Optional<OrdemServico> buscarPorId(Long ordemServicoId) {
            return java.util.Optional.ofNullable(ordemServico);
        }

        @Override
        public java.util.Optional<OrdemServico> buscarPorSagaId(String sagaId) {
            return java.util.Optional.ofNullable(ordemServico);
        }

        @Override
        public OrdemServico salvar(OrdemServico ordemServico) {
            this.ultimaOS = ordemServico;
            this.salvarCalls++;
            return ordemServico;
        }
    }

    private static class FakeProducer extends SqsProducer {
        private DiagnosticoFinalizadoEvent evento;

        private FakeProducer() {
            super(null, null, new QueueProperties(null, null, null, null, null));
        }

        @Override
        public void enviarDiagnosticoFinalizado(DiagnosticoFinalizadoEvent evento) {
            this.evento = evento;
        }
    }
}
