package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.*;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CancelarOrdemServicoUseCaseConfig {

    @Bean
    public CancelarOrdemServicoUseCase cancelarOrdemServicoUseCase(
            OrdemServicoRepository repository) {

        return new CancelarOrdemServicoUseCase(repository);
    }
}
