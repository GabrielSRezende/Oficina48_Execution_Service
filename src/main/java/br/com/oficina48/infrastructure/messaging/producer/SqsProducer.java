package br.com.oficina48.infrastructure.messaging.producer;

import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoFinalizadaEvent;
import br.com.oficina48.infrastructure.messaging.event.ExecucaoSolicitadaEvent;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.springframework.stereotype.Service;

@Service
public class SqsProducer {

    private final SqsTemplate sqsTemplate;

    public SqsProducer(SqsTemplate sqsTemplate) {
        this.sqsTemplate = sqsTemplate;
    }

    public void enviarDiagnosticoFinalizado(DiagnosticoFinalizadoEvent evento) {
        sqsTemplate.send(
                "diagnostico-finalizado",
                evento
        );
    }

    public void enviarDiagnosticoSolicitado(DiagnosticoSolicitadoEvent evento) {
        sqsTemplate.send(
                "diagnostico-solicitado",
                evento
        );
    }

    public void enviarExecucaoFinalizada(ExecucaoFinalizadaEvent evento) {
        sqsTemplate.send(
                "execucao-finalizada",
                evento
        );
    }
}