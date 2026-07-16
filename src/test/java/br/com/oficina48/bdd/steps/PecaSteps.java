package br.com.oficina48.bdd.steps;

import br.com.oficina48.application.dto.PecaRequest;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class PecaSteps {

    @LocalServerPort
    private int port;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private TestRestTemplate restTemplate;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private RequisicaoContext contexto;

    private PecaRequest pecaRequest;

    @Dado("que eu tenho uma nova peça válida com o nome {string}, código {string}, preço {double} e estoque {int}")
    public void queEuTenhoUmaNovaPecaValida(String nome, String codigo, double preco, int estoque) {
        pecaRequest = new PecaRequest(nome, codigo, BigDecimal.valueOf(preco), estoque);
    }

    @Dado("que eu tenho uma peça inválida sem nome, código {string}, preço {double} e estoque {int}")
    public void queEuTenhoUmaPecaInvalidaSemNome(String codigo, double preco, int estoque) {
        pecaRequest = new PecaRequest(null, codigo, BigDecimal.valueOf(preco), estoque);
    }

    @Quando("eu envio uma requisição para cadastrar a peça")
    public void euEnvioUmaRequisicaoParaCadastrarAPeca() {
        String url = "http://localhost:" + port + "/pecas";
        HttpEntity<PecaRequest> request = new HttpEntity<>(pecaRequest);
        contexto.setResponseEntity(restTemplate.exchange(url, HttpMethod.POST, request, Object.class));
    }

    @Então("o sistema deve salvar a peça com sucesso")
    public void oSistemaDeveSalvarAPecaComSucesso() {
        assertThat(contexto.getResponseEntity().getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(contexto.getResponseEntity().getBody()).isNotNull();
    }

    @Quando("eu envio uma requisição para listar todas as peças")
    public void euEnvioUmaRequisicaoParaListarTodasAsPecas() {
        String url = "http://localhost:" + port + "/pecas";
        contexto.setResponseEntity(restTemplate.getForEntity(url, Object.class));
    }

    @Então("o sistema deve responder com o status HTTP {int}")
    public void oSistemaDeveResponderComOStatusHTTP(int statusCode) {
        assertThat(contexto.getResponseEntity().getStatusCode().value()).isEqualTo(statusCode);
    }

    @Então("o sistema deve retornar o status HTTP {int}")
    public void oSistemaDeveRetornarOStatusHTTP(int statusCode) {
        assertThat(contexto.getResponseEntity().getStatusCode().value()).isEqualTo(statusCode);
    }
}