package br.com.oficina48.infrastructure.config;


import br.com.oficina48.application.usecase.IniciarExecucaoUseCase;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExecucaoUseCaseConfig {

    @Bean
    public IniciarExecucaoUseCase iniciarExecucaoUseCase(
            OrdemServicoRepository repository) {

        return new IniciarExecucaoUseCase(repository);

    }
}
