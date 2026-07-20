package br.com.oficina48.interfaces.controller;

import br.com.oficina48.application.dto.ServicoRequest;
import br.com.oficina48.application.usecase.servico.*;
import br.com.oficina48.domain.model.Servico;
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
class ServicoControllerTest {

    @Mock
    private AtualizarServicoUseCase atualizarServicoUseCase;

    @Mock
    private BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    @Mock
    private CriarServicoUseCase criarServicoUseCase;

    @Mock
    private ExcluirServicoUseCase excluirServicoUseCase;

    @Mock
    private ListarServicoUseCase listarServicoUseCase;

    @InjectMocks
    private ServicoController controller;

    @Test
    void deveListarServicosComSucesso() {
        Servico servico = new Servico("Alinhamento", "Alinhamento completo", BigDecimal.valueOf(120));

        when(listarServicoUseCase.executar()).thenReturn(List.of(servico));

        ResponseEntity<?> response = controller.listarServicos();

        assertEquals(200, response.getStatusCode().value());
        verify(listarServicoUseCase).executar();
    }

    @Test
    void deveDeletarServicoComSucesso() {
        Long id = 1L;

        ResponseEntity<Void> response = controller.excluir(id);

        assertEquals(204, response.getStatusCode().value());
        verify(excluirServicoUseCase).executar(id);
    }

    @Test
    void devePropagarExcecaoAoDeletarServicoInexistente() {
        Long id = 99L;

        doThrow(new EntityNotFoundException("Serviço com id [%s] não encontrado", id))
                .when(excluirServicoUseCase)
                .executar(id);

        assertThrows(EntityNotFoundException.class, () -> controller.excluir(id));

        verify(excluirServicoUseCase).executar(id);
    }

    @Test
    void deveAtualizarServicoComSucesso() {
        Long id = 1L;

        ServicoRequest request = mock(ServicoRequest.class);
        Servico servicoRequest = new Servico("Novo serviço", "Nova descrição", BigDecimal.valueOf(200));
        Servico servicoAtualizado = new Servico("Novo serviço", "Nova descrição", BigDecimal.valueOf(200));

        when(request.createModel()).thenReturn(servicoRequest);
        when(atualizarServicoUseCase.executar(id, servicoRequest)).thenReturn(servicoAtualizado);

        ResponseEntity<?> response = controller.atualizar(id, request);

        assertEquals(200, response.getStatusCode().value());
        verify(atualizarServicoUseCase).executar(id, servicoRequest);
    }
}