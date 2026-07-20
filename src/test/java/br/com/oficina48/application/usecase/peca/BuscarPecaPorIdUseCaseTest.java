package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuscarPecaPorIdUseCaseTest {

    @Mock
    private PecaRepository repository;

    @InjectMocks
    private BuscarPecaPorIdUseCase useCase;

    @Test
    void deveBuscarPecaPorIdComSucesso() {
        Long id = 1L;
        Peca peca = new Peca("Filtro", "FAB-001", BigDecimal.TEN, 5);

        when(repository.buscarPorId(id)).thenReturn(Optional.of(peca));

        Peca resultado = useCase.executar(id);

        assertNotNull(resultado);
        assertEquals("Filtro", resultado.getNome());

        verify(repository).buscarPorId(id);
    }

    @Test
    void deveLancarExcecaoQuandoPecaNaoForEncontrada() {
        Long id = 99L;

        when(repository.buscarPorId(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(id));

        verify(repository).buscarPorId(id);
    }
}