package br.com.oficina48.infrastructure.messaging.consumer;

import br.com.oficina48.application.usecase.ordemservico.IniciarDiagnosticoOrdemServicoUseCase;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoSolicitadoEvent;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.stereotype.Component;

@Component
public class DiagnosticoSolicitadoConsumer {

    private final IniciarDiagnosticoOrdemServicoUseCase useCase;

    public DiagnosticoSolicitadoConsumer(IniciarDiagnosticoOrdemServicoUseCase useCase) {
        this.useCase = useCase;
    }

    @SqsListener("diagnostico-solicitado")
    public void receber(DiagnosticoSolicitadoEvent evento) {
        System.out.println("==========================================");
        System.out.println("EXECUTION SERVICE: SOLICITAÇÃO DE DIAGNÓSTICO RECEBIDA");
        System.out.println("Iniciando diagnóstico para a OS de ID: " + evento.ordemServicoId());
        System.out.println("Veículo: " + evento.modeloVeiculo() + " [" + evento.placaVeiculo() + "]");
        System.out.println("==========================================");


        this.useCase.executar(
                evento.ordemServicoId()
        );
    }
}