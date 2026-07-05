package br.com.oficina48.infrastructure.config;


import br.com.oficina48.application.usecase.IniciarExecucaoUseCase;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.domain.saga.DiagnosticoSagaRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExecucaoUseCaseConfig {

    @Bean
    public IniciarExecucaoUseCase iniciarExecucaoUseCase(
            OrdemServicoRepository repository,
            DiagnosticoSagaRepository diagnosticoSagaRepository,
            SqsProducer producer) {

        return new IniciarExecucaoUseCase(repository, diagnosticoSagaRepository, producer);

    }
}
