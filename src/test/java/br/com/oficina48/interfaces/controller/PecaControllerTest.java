package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.PecaRequest;
import br.com.oficina48.application.usecase.peca.*;
import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PecaControllerTest {

    @Mock
    private AtualizarPecaUseCase atualizarPecaUseCase;

    @Mock
    private BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;

    @Mock
    private CriarPecaUseCase criarPecaUseCase;

    @Mock
    private DeletarPecaUseCase deletarPecaUseCase;

    @Mock
    private ListarPecasUseCase listarPecasUseCase;

    @InjectMocks
    private PecaController controller;

    @Test
    void deveListarPecasComSucesso() {
        Peca peca = new Peca("Filtro", "FAB-001", BigDecimal.TEN, 5);

        when(listarPecasUseCase.executar()).thenReturn(List.of(peca));

        ResponseEntity<?> response = controller.listar();

        assertEquals(200, response.getStatusCode().value());
        verify(listarPecasUseCase).executar();
    }

    @Test
    void deveBuscarPecaPorIdComSucesso() {
        Long id = 1L;
        Peca peca = new Peca("Filtro", "FAB-001", BigDecimal.TEN, 5);

        when(buscarPecaPorIdUseCase.executar(id)).thenReturn(peca);

        ResponseEntity<?> response = controller.buscarPorId(id);

        assertEquals(200, response.getStatusCode().value());
        verify(buscarPecaPorIdUseCase).executar(id);
    }

    @Test
    void devePropagarExcecaoAoBuscarPecaInexistente() {
        Long id = 99L;

        when(buscarPecaPorIdUseCase.executar(id))
                .thenThrow(new EntityNotFoundException("Peça com id [%s] não encontrado", id));

        assertThrows(EntityNotFoundException.class, () -> controller.buscarPorId(id));

        verify(buscarPecaPorIdUseCase).executar(id);
    }

    @Test
    void deveDeletarPecaComSucesso() {
        Long id = 1L;

        ResponseEntity<Void> response = controller.deletar(id);

        assertEquals(204, response.getStatusCode().value());
        verify(deletarPecaUseCase).executar(id);
    }

    @Test
    void devePropagarExcecaoAoDeletarPecaInexistente() {
        Long id = 99L;

        doThrow(new EntityNotFoundException("Peça com id [%s] não encontrado", id))
                .when(deletarPecaUseCase)
                .executar(id);

        assertThrows(EntityNotFoundException.class, () -> controller.deletar(id));

        verify(deletarPecaUseCase).executar(id);
    }

    @Test
    void deveAtualizarPecaComSucesso() {
        Long id = 1L;

        PecaRequest request = new PecaRequest(
                "Filtro novo",
                "FAB-002",
                BigDecimal.valueOf(50),
                10
        );

        Peca pecaAtualizada = new Peca("Filtro novo", "FAB-002", BigDecimal.valueOf(50), 10);

        when(atualizarPecaUseCase.executar(eq(id), any(Peca.class))).thenReturn(pecaAtualizada);

        ResponseEntity<?> response = controller.atualizar(id, request);

        assertEquals(200, response.getStatusCode().value());
        verify(atualizarPecaUseCase).executar(eq(id), any(Peca.class));
    }
}