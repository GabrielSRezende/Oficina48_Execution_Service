package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtualizarInsumoUseCaseTest {

    @Mock
    private InsumoRepository repository;

    @Mock
    private BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    @InjectMocks
    private AtualizarInsumoUseCase useCase;

    @Test
    void deveAtualizarInsumoComSucesso() {
        Long id = 1L;

        Insumo existente = mock(Insumo.class);
        Insumo novosDados = mock(Insumo.class);

        when(buscarInsumoPorIdUseCase.executar(id)).thenReturn(existente);
        when(repository.salvar(existente)).thenReturn(existente);

        Insumo resultado = useCase.executar(id, novosDados);

        assertNotNull(resultado);
        verify(buscarInsumoPorIdUseCase).executar(id);
        verify(repository).salvar(existente);
    }

    @Test
    void devePropagarExcecaoQuandoInsumoNaoForEncontrado() {
        Long id = 99L;
        Insumo novosDados = mock(Insumo.class);

        when(buscarInsumoPorIdUseCase.executar(id))
                .thenThrow(new EntityNotFoundException("Insumo com id [%s] não encontrado", id));

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(id, novosDados));

        verify(repository, never()).salvar(any());
    }
}