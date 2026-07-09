package br.com.oficina48.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record FinalizarDiagnosticoRequest(
        List<ItemFinalizacaoRequest> insumos,
        List<ItemFinalizacaoRequest> pecas,
        List<ItemFinalizacaoRequest> servicos
) {
    public record ItemFinalizacaoRequest(
            String id,
            String nome,
            BigDecimal preco,
            Integer quantidade
    ) {
    }
}
