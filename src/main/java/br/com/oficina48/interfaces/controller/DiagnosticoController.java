package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.usecase.FinalizarDiagnosticoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/diagnosticos")
public class DiagnosticoController {

    private final FinalizarDiagnosticoUseCase useCase;

    public DiagnosticoController(FinalizarDiagnosticoUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/{ordemServicoId}/finalizar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> finalizar(@PathVariable Long ordemServicoId) {
        useCase.executar(ordemServicoId);
        return ResponseEntity.noContent().build();
    }
}