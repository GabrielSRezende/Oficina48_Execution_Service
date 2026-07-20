package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuscarInsumoPorIdUseCaseTest {

    @Mock
    private InsumoRepository repository;

    @InjectMocks
    private BuscarInsumoPorIdUseCase useCase;

    @Test
    void deveBuscarInsumoPorIdComSucesso() {
        Long id = 1L;
        Insumo insumo = mock(Insumo.class);

        when(repository.buscarPorId(id)).thenReturn(Optional.of(insumo));

        Insumo resultado = useCase.executar(id);

        assertNotNull(resultado);
        verify(repository).buscarPorId(id);
    }

    @Test
    void deveLancarExcecaoQuandoInsumoNaoForEncontrado() {
        Long id = 99L;

        when(repository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(id));

        verify(repository).buscarPorId(id);
    }
}