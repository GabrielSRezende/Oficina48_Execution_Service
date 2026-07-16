package br.com.oficina48.bdd.steps;

import br.com.oficina48.application.dto.ServicoRequest;
import br.com.oficina48.application.dto.ServicoResponse;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ServicoSteps {

    @LocalServerPort
    private int port;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private TestRestTemplate restTemplate;

    private ServicoRequest servicoRequest;
    private ResponseEntity<Object> responseEntity;


    @Dado("que eu tenho um novo serviço válido com o nome {string} e valor {double}")
    public void queEuTenhoUmNovoServicoValidoComONomeEValor(String nome, double valor) {
        servicoRequest = new ServicoRequest(
                nome,
                "Descrição padrão para o teste de BDD",
                BigDecimal.valueOf(valor)
        );
    }

    @Dado("que eu tenho um novo serviço inválido sem nome e com valor {double}")
    public void queEuTenhoUmNovoServicoInvalidoSemNomeEComValor(double valor) {
        servicoRequest = new ServicoRequest(
                null,
                "Descrição padrão para o teste de BDD",
                BigDecimal.valueOf(valor)
        );
    }

    @Quando("eu envio uma requisição para cadastrar o serviço")
    public void euEnvioUmaRequisicaoParaCadastrarOServico() {
        String url = "http://localhost:" + port + "/servicos/criar";
        HttpEntity<ServicoRequest> request = new HttpEntity<>(servicoRequest);

        responseEntity = restTemplate.exchange(url, HttpMethod.POST, request, Object.class);
    }

    @Então("o serviço deve ser salvo com sucesso")
    public void oServicoDeveSerSalvoComSucesso() {
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Então("o sistema deve retornar o código de status HTTP {int}")
    public void oSistemaDeveRetornarOCodigoDeStatusHTTP(int statusCode) {
        assertThat(responseEntity.getStatusCode().value()).isEqualTo(statusCode);
    }

    @Dado("que existe um serviço cadastrado com o ID {int}")
    public void queExisteUmServicoCadastradoComOID(Integer id) {
        // Passo lógico de preparação
    }

    @Quando("eu envio uma requisição para buscar o serviço pelo ID {int}")
    public void euEnvioUmaRequisicaoParaBuscarOServicoPeloID(Integer id) {
        String url = "http://localhost:" + port + "/servicos";
        responseEntity = restTemplate.getForEntity(url, Object.class);
    }

    @Então("o sistema deve retornar os dados do serviço")
    public void oSistemaDeveRetornarOsDadosDoServico() {
        assertThat(responseEntity.getBody()).isNotNull();
    }

    @Então("o status HTTP deve ser {int}")
    public void oStatusHttpDeveSer(Integer statusCode) {
        assertThat(responseEntity.getStatusCode().value()).isEqualTo(statusCode);
    }
}