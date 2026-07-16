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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtualizarPecaUseCaseTest {

    @Mock
    private PecaRepository repository;

    @Mock
    private BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;

    @InjectMocks
    private AtualizarPecaUseCase useCase;

    @Test
    void deveAtualizarPecaComSucesso() {
        Long id = 1L;

        Peca existente = new Peca("Nome antigo", "OLD", BigDecimal.TEN, 2);
        Peca dadosAtualizados = new Peca("Nome novo", "NEW", BigDecimal.valueOf(99), 8);

        when(buscarPecaPorIdUseCase.executar(id)).thenReturn(existente);
        when(repository.salvar(existente)).thenReturn(existente);

        Peca resultado = useCase.executar(id, dadosAtualizados);

        assertNotNull(resultado);
        assertEquals("Nome novo", resultado.getNome());
        assertEquals("NEW", resultado.getCodigoFabricante());
        assertEquals(BigDecimal.valueOf(99), resultado.getPreco());
        assertEquals(8, resultado.getQuantidadeEstoque());

        verify(buscarPecaPorIdUseCase).executar(id);
        verify(repository).salvar(existente);
    }

    @Test
    void devePropagarExcecaoQuandoPecaNaoForEncontrada() {
        Long id = 99L;
        Peca dadosAtualizados = new Peca("Nome novo", "NEW", BigDecimal.valueOf(99), 8);

        when(buscarPecaPorIdUseCase.executar(id))
                .thenThrow(new EntityNotFoundException("Peça com id [%s] não encontrado", id));

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(id, dadosAtualizados));

        verify(repository, never()).salvar(any());
    }
}