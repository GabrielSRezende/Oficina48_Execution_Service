package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.IniciarDiagnosticoOrdemServicoUseCase;
import br.com.oficina48.domain.model.*;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.infrastructure.database.mongo.OrdemServicoDocument;
import br.com.oficina48.infrastructure.repository.OrdemServicoRepositoryImpl;
import br.com.oficina48.infrastructure.repository.jpa.OrdemServicoMongoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

import static br.com.oficina48.domain.enums.StatusOrdemServico.EM_DIAGNOSTICO;
import static br.com.oficina48.domain.enums.StatusOrdemServico.RECEBIDA;

@Component
public class DiagnosticoSolicitadoConsumer {

    private final IniciarDiagnosticoOrdemServicoUseCase useCase;
    private final SqsProducer producer;

    public DiagnosticoSolicitadoConsumer(IniciarDiagnosticoOrdemServicoUseCase useCase, SqsProducer producer) {
        this.useCase = useCase;
        this.producer = producer;
    }

    @SqsListener("diagnostico-solicitado")
    public void receber(DiagnosticoSolicitadoEvent evento) {
        OrdemServico os = new OrdemServico();
        os.setId(evento.ordemServicoId());
        os.setDataAbertura(LocalDateTime.now());
        os.setStatus(RECEBIDA);

        br.com.oficina48.domain.model.Veiculo veiculo = new br.com.oficina48.domain.model.Veiculo();
        veiculo.setId(evento.veiculoId());
        veiculo.setModelo(evento.modeloVeiculo());
        veiculo.setPlaca(evento.placaVeiculo());
        os.setVeiculo(veiculo);


        if (evento.servicos() != null) {
            evento.servicos().forEach(s -> {
                Servico servico = new Servico();
                servico.setDescricao(s.descricao());
                os.adicionarServico(servico, s.quantidade());
            });
        }

        if (evento.pecas() != null) {
            evento.pecas().forEach(p -> {
                Peca peca = new Peca();
                peca.setId(p.id());
                peca.setNome(p.descricao()); // Ajuste se no seu modelo for getNome/getDescricao
                os.adicionarPeca(peca, p.quantidade());
            });
        }

        if (evento.insumos() != null) {
            evento.insumos().forEach(i -> {
                Insumo insumo = new Insumo();
                insumo.setId(i.id());
                insumo.setNome(i.descricao());
                os.adicionarInsumo(insumo, i.quantidade());
            });
        }

        this.useCase.executar(os);

        this.producer.enviarDiagnosticoFinalizado(
                new DiagnosticoFinalizadoEvent(evento.ordemServicoId())
        );
    }
}
