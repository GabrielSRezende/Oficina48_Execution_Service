package br.com.oficina48.bdd;

import io.cucumber.spring.CucumberContextConfiguration;
import jakarta.annotation.PostConstruct;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import io.awspring.cloud.sqs.operations.SqsTemplate; // IMPORTANTE: Adicione o import do SqsTemplate
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlResponse;

import java.util.concurrent.CompletableFuture;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class CucumberSpringConfiguration {

    @MockitoBean
    private SqsAsyncClient sqsAsyncClient;

    @MockitoBean
    private SqsTemplate sqsTemplate;

    @PostConstruct
    public void setupMocks() {
        GetQueueUrlResponse mockResponse = GetQueueUrlResponse.builder()
                .queueUrl("https://sqs.us-east-1.amazonaws.com/123456789012/diagnostico-solicitado")
                .build();

        Mockito.when(sqsAsyncClient.getQueueUrl(Mockito.any(GetQueueUrlRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(mockResponse));
    }
}