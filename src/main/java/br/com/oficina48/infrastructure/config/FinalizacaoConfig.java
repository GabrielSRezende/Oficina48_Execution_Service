package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.FinalizarDiagnosticoUseCase;
import br.com.oficina48.application.usecase.FinalizarExecucaoUseCase;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FinalizacaoConfig {

    @Bean
    public FinalizarDiagnosticoUseCase finalizarDiagnosticoUseCase(
            OrdemServicoRepository repository,
            SqsProducer producer) {
        return new FinalizarDiagnosticoUseCase(repository, producer);
    }

    @Bean
    public FinalizarExecucaoUseCase finalizarExecucaoUseCase(SqsProducer producer) {
        return new FinalizarExecucaoUseCase(producer);
    }
}
