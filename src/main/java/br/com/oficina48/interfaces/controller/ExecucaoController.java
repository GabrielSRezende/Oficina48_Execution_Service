package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.usecase.FinalizarExecucaoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/execucoes")
public class ExecucaoController {

    private final FinalizarExecucaoUseCase useCase;

    public ExecucaoController(FinalizarExecucaoUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/{ordemServicoId}/finalizar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void finalizar(@PathVariable Long ordemServicoId) {
        useCase.executar(ordemServicoId);
    }
}
