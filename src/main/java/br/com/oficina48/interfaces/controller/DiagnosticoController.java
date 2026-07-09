package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.ComunicarErroRequest;
import br.com.oficina48.application.dto.FinalizarDiagnosticoRequest;
import br.com.oficina48.application.usecase.ComunicarFalhaUseCase;
import br.com.oficina48.application.usecase.FinalizarDiagnosticoUseCase;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoItemEvent;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/diagnosticos")
public class DiagnosticoController {

    private final FinalizarDiagnosticoUseCase useCase;
    private final ComunicarFalhaUseCase falhaUseCase;

    public DiagnosticoController(
            FinalizarDiagnosticoUseCase useCase,
            ComunicarFalhaUseCase falhaUseCase
    ) {
        this.useCase = useCase;
        this.falhaUseCase = falhaUseCase;
    }

    @PostMapping("/{ordemServicoId}/finalizar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> finalizar(
            @PathVariable Long ordemServicoId,
            @RequestBody FinalizarDiagnosticoRequest request
    ) {
        useCase.executar(
                ordemServicoId,
                toEvents(request.insumos()),
                toEvents(request.pecas()),
                toEvents(request.servicos())
        );
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{ordemServicoId}/comunicar-falha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> comunicarErro(@RequestBody ComunicarErroRequest request, @PathVariable Long ordemServicoId) {
        falhaUseCase.executar(request.motivoErro(), ordemServicoId);
        return ResponseEntity.noContent().build();
    }

    private List<DiagnosticoItemEvent> toEvents(List<FinalizarDiagnosticoRequest.ItemFinalizacaoRequest> items) {
        if (items == null) {
            return List.of();
        }

        return items.stream()
                .map(item -> new DiagnosticoItemEvent(item.id(), item.nome(), item.preco(), item.quantidade()))
                .toList();
    }
}
