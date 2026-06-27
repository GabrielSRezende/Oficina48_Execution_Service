package br.com.oficina48.application.service;

import br.com.oficina48.application.model.DiagnosticoResultado;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DefaultDiagnosticoService implements DiagnosticoService {

    @Override
    public DiagnosticoResultado executar(DiagnosticoSolicitadoEvent event) {
        if (event.ordemServicoId() == null) {
            throw new DiagnosticoNegocioException("ordemServicoId obrigatorio para executar o diagnostico");
        }
        if (event.veiculoId() == null) {
            throw new DiagnosticoNegocioException("veiculoId obrigatorio para executar o diagnostico");
        }

        return new DiagnosticoResultado(
                defaultIfNull(event.servicos()),
                defaultIfNull(event.pecas()),
                defaultIfNull(event.insumos()),
                "Diagnostico concluido pelo Execution Service"
        );
    }

    private <T> List<T> defaultIfNull(List<T> values) {
        return values == null ? List.of() : List.copyOf(values);
    }
}
