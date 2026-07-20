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

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeletarPecaUseCaseTest {

    @Mock
    private PecaRepository repository;

    @Mock
    private BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;

    @InjectMocks
    private DeletarPecaUseCase useCase;

    @Test
    void deveDeletarPecaComSucesso() {
        Long id = 1L;
        Peca peca = new Peca("Filtro", "FAB-001", BigDecimal.TEN, 5);

        when(buscarPecaPorIdUseCase.executar(id)).thenReturn(peca);

        useCase.executar(id);

        verify(buscarPecaPorIdUseCase).executar(id);
        verify(repository).deletar(id);
    }

    @Test
    void devePropagarExcecaoQuandoPecaNaoForEncontrada() {
        Long id = 99L;

        when(buscarPecaPorIdUseCase.executar(id))
                .thenThrow(new EntityNotFoundException("Peça com id [%s] não encontrado", id));

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(id));

        verify(repository, never()).deletar(anyLong());
    }
}