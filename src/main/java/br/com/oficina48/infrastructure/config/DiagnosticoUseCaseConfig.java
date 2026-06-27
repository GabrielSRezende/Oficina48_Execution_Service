package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.IniciarDiagnosticoUseCase;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DiagnosticoUseCaseConfig {

    @Bean
    public IniciarDiagnosticoUseCase iniciarDiagnosticoUseCase(
            OrdemServicoRepository repository) {

        return new IniciarDiagnosticoUseCase(repository);
    }
}
