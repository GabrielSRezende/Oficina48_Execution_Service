package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.ComunicarFalhaUseCase;
import br.com.oficina48.application.usecase.IniciarDiagnosticoUseCase;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DiagnosticoUseCaseConfig {

    @Bean
    public IniciarDiagnosticoUseCase iniciarDiagnosticoUseCase(
            OrdemServicoRepository repository) {

        return new IniciarDiagnosticoUseCase(repository);
    }

    @Bean
    public ComunicarFalhaUseCase comunicarFalhaUseCase (
            OrdemServicoRepository repository,
            SqsProducer producer
    ) {
        return new ComunicarFalhaUseCase(repository, producer);
    }
}
