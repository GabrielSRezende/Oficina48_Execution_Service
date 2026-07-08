package br.com.oficina48.infrastructure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "queue")
public record QueueProperties(
        String diagnosticoSolicitado,
        String execucaoSolicitada,
        String diagnosticoFinalizado,
        String execucaoFinalizada,
        String falhaExecutionService
) {
}
