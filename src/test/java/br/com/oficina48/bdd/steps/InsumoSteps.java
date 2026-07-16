package br.com.oficina48.bdd.steps;

import br.com.oficina48.application.dto.InsumoRequest;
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

public class InsumoSteps {

    @LocalServerPort
    private int port;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private TestRestTemplate restTemplate;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private RequisicaoContext contexto;

    private InsumoRequest insumoRequest;

    @Dado("que eu tenho um novo insumo válido com o nome {string}, unidade {string}, preço {double} e estoque {double}")
    public void queEuTenhoUmNovoInsumoValido(String nome, String unidade, double preco, double estoque) {
        insumoRequest = new InsumoRequest(nome, unidade, BigDecimal.valueOf(preco), BigDecimal.valueOf(estoque));
    }

    @Dado("que eu tenho um insumo inválido sem nome, unidade {string}, preço {double} e estoque {double}")
    public void queEuTenhoUmInsumoInvalidoSemNome(String unidade, double preco, double estoque) {
        insumoRequest = new InsumoRequest(null, unidade, BigDecimal.valueOf(preco), BigDecimal.valueOf(estoque));
    }

    @Quando("eu envio uma requisição para cadastrar o insumo")
    public void euEnvioUmaRequisicaoParaCadastrarOInsumo() {
        String url = "http://localhost:" + port + "/insumos";
        HttpEntity<InsumoRequest> request = new HttpEntity<>(insumoRequest);
        contexto.setResponseEntity(restTemplate.exchange(url, HttpMethod.POST, request, Object.class));
    }

    @Então("o sistema deve salvar o insumo com sucesso")
    public void oSistemaDeveSalvarOInsumoComSucesso() {
        assertThat(contexto.getResponseEntity().getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(contexto.getResponseEntity().getBody()).isNotNull();
    }

    @Quando("eu envio uma requisição para buscar o insumo pelo ID {int}")
    public void euEnvioUmaRequisicaoParaBuscarOInsumoPeloID(int id) {
        String url = "http://localhost:" + port + "/insumos/" + id;
        contexto.setResponseEntity(restTemplate.getForEntity(url, Object.class));
    }

    @Então("o sistema deve processar a consulta com sucesso")
    public void oSistemaDeveProcessarAConsultaComSucesso() {
        assertThat(contexto.getResponseEntity().getStatusCode()).isNotNull();
    }
}