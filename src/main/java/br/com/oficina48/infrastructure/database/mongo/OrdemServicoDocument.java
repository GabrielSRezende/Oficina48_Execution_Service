package br.com.oficina48.infrastructure.database.mongo;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "ordens_servico")
@Getter
@Setter
public class OrdemServicoDocument {

    @Id
    private Long id;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataUltimaAlteracao;
    private String status;
    private String modeloVeiculo;
    private String placaVeiculo;

    private List<ItemSubDocumento> servicos;
    private List<ItemSubDocumento> pecas;
    private List<ItemSubDocumento> insumos;

    public OrdemServicoDocument() {}

    public OrdemServicoDocument(OrdemServico dominio) {
        this.id = dominio.getId();
        this.dataAbertura = dominio.getDataAbertura();
        this.dataUltimaAlteracao = dominio.getDataUltimaAlteracao();
        this.status = dominio.getStatus() != null ? dominio.getStatus().name() : null;
        if (dominio.getVeiculo() != null) {
            this.modeloVeiculo = dominio.getVeiculo().getModelo();
            this.placaVeiculo = dominio.getVeiculo().getPlaca();
        }
    }

    public void atualizarItensDoEvento(DiagnosticoSolicitadoEvent evento) {
        this.servicos = evento.servicos().stream().map(s -> new ItemSubDocumento(s.id(), s.descricao(), s.quantidade())).toList();
        this.pecas = evento.pecas().stream().map(p -> new ItemSubDocumento(p.id(), p.descricao(), p.quantidade())).toList();
        this.insumos = evento.insumos().stream().map(i -> new ItemSubDocumento(i.id(), i.descricao(), i.quantidade().intValue())).toList();
    }

    public OrdemServico toDomain() {
        OrdemServico dominio = new OrdemServico();
        dominio.setId(this.id);
        dominio.setDataAbertura(this.dataAbertura);
        dominio.setDataUltimaAlteracao(this.dataUltimaAlteracao);
        if (this.status != null) {
            dominio.setStatus(StatusOrdemServico.valueOf(this.status));
        }
        return dominio;
    }

    public record ItemSubDocumento(Long id, String descricao, Integer quantidade) {}
}