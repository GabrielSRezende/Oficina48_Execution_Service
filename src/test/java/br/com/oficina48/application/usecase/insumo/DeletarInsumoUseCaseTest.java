package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeletarInsumoUseCaseTest {

    @Mock
    private InsumoRepository repository;

    @Mock
    private BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    @InjectMocks
    private DeletarInsumoUseCase useCase;

    @Test
    void deveDeletarInsumoComSucesso() {
        Long id = 1L;
        Insumo insumo = mock(Insumo.class);

        when(buscarInsumoPorIdUseCase.executar(id)).thenReturn(insumo);

        useCase.executar(id);

        verify(buscarInsumoPorIdUseCase).executar(id);
        verify(repository).deletar(id);
    }

    @Test
    void devePropagarExcecaoQuandoInsumoNaoForEncontrado() {
        Long id = 99L;

        when(buscarInsumoPorIdUseCase.executar(id))
                .thenThrow(new EntityNotFoundException("Insumo com id [%s] não encontrado", id));

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(id));

        verify(repository, never()).deletar(anyLong());
    }
}