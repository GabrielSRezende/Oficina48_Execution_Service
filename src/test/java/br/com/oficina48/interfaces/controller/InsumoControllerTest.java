package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.InsumoRequest;
import br.com.oficina48.application.usecase.insumo.*;
import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InsumoControllerTest {

    @Mock
    private AtualizarInsumoUseCase atualizarInsumoUseCase;

    @Mock
    private BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    @Mock
    private CriarInsumoUseCase criarInsumoUseCase;

    @Mock
    private DeletarInsumoUseCase deletarInsumoUseCase;

    @Mock
    private ListarInsumosUseCase listarInsumosUseCase;

    @InjectMocks
    private InsumoController controller;

    @Test
    void deveListarInsumosComSucesso() {
        Insumo insumo = mock(Insumo.class);

        when(listarInsumosUseCase.executar()).thenReturn(List.of(insumo));

        ResponseEntity<?> response = controller.listar();

        assertEquals(200, response.getStatusCode().value());
        verify(listarInsumosUseCase).executar();
    }

    @Test
    void deveBuscarInsumoPorIdComSucesso() {
        Long id = 1L;
        Insumo insumo = mock(Insumo.class);

        when(buscarInsumoPorIdUseCase.executar(id)).thenReturn(insumo);

        ResponseEntity<?> response = controller.buscarPorId(id);

        assertEquals(200, response.getStatusCode().value());
        verify(buscarInsumoPorIdUseCase).executar(id);
    }

    @Test
    void devePropagarExcecaoAoBuscarInsumoInexistente() {
        Long id = 99L;

        when(buscarInsumoPorIdUseCase.executar(id))
                .thenThrow(new EntityNotFoundException("Insumo com id [%s] não encontrado", id));

        assertThrows(EntityNotFoundException.class, () -> controller.buscarPorId(id));

        verify(buscarInsumoPorIdUseCase).executar(id);
    }

    @Test
    void deveDeletarInsumoComSucesso() {
        Long id = 1L;

        ResponseEntity<Void> response = controller.deletar(id);

        assertEquals(204, response.getStatusCode().value());
        verify(deletarInsumoUseCase).executar(id);
    }

    @Test
    void devePropagarExcecaoAoDeletarInsumoInexistente() {
        Long id = 99L;

        doThrow(new EntityNotFoundException("Insumo com id [%s] não encontrado", id))
                .when(deletarInsumoUseCase)
                .executar(id);

        assertThrows(EntityNotFoundException.class, () -> controller.deletar(id));

        verify(deletarInsumoUseCase).executar(id);
    }

    @Test
    void deveAtualizarInsumoComSucesso() {
        Long id = 1L;

        InsumoRequest request = mock(InsumoRequest.class);
        Insumo insumoRequest = mock(Insumo.class);
        Insumo insumoAtualizado = mock(Insumo.class);

        when(request.createModel()).thenReturn(insumoRequest);
        when(atualizarInsumoUseCase.executar(id, insumoRequest)).thenReturn(insumoAtualizado);

        ResponseEntity<?> response = controller.atualizar(id, request);

        assertEquals(200, response.getStatusCode().value());
        verify(atualizarInsumoUseCase).executar(id, insumoRequest);
    }
}