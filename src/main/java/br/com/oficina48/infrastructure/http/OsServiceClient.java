package br.com.oficina48.infrastructure.http;

import br.com.oficina48.infrastructure.http.dto.DiagnosticoResultadoCallbackRequest;
import br.com.oficina48.infrastructure.properties.OsServiceProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OsServiceClient {

    private static final Logger log = LoggerFactory.getLogger(OsServiceClient.class);

    private final RestClient osServiceRestClient;
    private final OsServiceProperties osServiceProperties;

    public OsServiceClient(RestClient osServiceRestClient, OsServiceProperties osServiceProperties) {
        this.osServiceRestClient = osServiceRestClient;
        this.osServiceProperties = osServiceProperties;
    }

    public void enviarResultado(DiagnosticoResultadoCallbackRequest request) {
        log.info(
                "Enviando callback HTTP para os_service: sagaId={}, ordemServicoId={}",
                request.sagaId(),
                request.ordemServicoId()
        );
        osServiceRestClient.post()
                .uri(osServiceProperties.callbackPath())
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}
