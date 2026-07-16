package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListarInsumosUseCaseTest {

    @Mock
    private InsumoRepository repository;

    @InjectMocks
    private ListarInsumosUseCase useCase;

    @Test
    void deveListarInsumosComSucesso() {
        Insumo insumo = mock(Insumo.class);

        when(repository.listarTodos()).thenReturn(List.of(insumo));

        List<Insumo> resultado = useCase.executar();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(repository).listarTodos();
    }

    @Test
    void devePropagarExcecaoQuandoRepositoryFalhar() {
        when(repository.listarTodos()).thenThrow(new RuntimeException("Erro ao listar"));

        assertThrows(RuntimeException.class, () -> useCase.executar());

        verify(repository).listarTodos();
    }
}