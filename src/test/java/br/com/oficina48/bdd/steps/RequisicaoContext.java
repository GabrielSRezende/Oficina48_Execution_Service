package br.com.oficina48.bdd.steps;

import io.cucumber.spring.ScenarioScope;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
public class RequisicaoContext {
    private ResponseEntity<Object> responseEntity;

    public ResponseEntity<Object> getResponseEntity() {
        return responseEntity;
    }

    public void setResponseEntity(ResponseEntity<Object> responseEntity) {
        this.responseEntity = responseEntity;
    }
}