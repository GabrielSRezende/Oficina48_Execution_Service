package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListarPecasUseCaseTest {

    @Mock
    private PecaRepository repository;

    @InjectMocks
    private ListarPecasUseCase useCase;

    @Test
    void deveListarPecasComSucesso() {
        Peca peca = new Peca("Filtro", "FAB-001", BigDecimal.TEN, 5);

        when(repository.listarTodos()).thenReturn(List.of(peca));

        List<Peca> resultado = useCase.executar();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
            assertEquals("Filtro", resultado.get(0).getNome());

        verify(repository).listarTodos();
    }

    @Test
    void devePropagarExcecaoQuandoRepositoryFalhar() {
        when(repository.listarTodos()).thenThrow(new RuntimeException("Erro ao listar"));

        assertThrows(RuntimeException.class, () -> useCase.executar());

        verify(repository).listarTodos();
    }
}