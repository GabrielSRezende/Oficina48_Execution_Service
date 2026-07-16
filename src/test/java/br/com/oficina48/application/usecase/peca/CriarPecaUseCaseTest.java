package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CriarPecaUseCaseTest {

    @Mock
    private PecaRepository repository;

    @InjectMocks
    private CriarPecaUseCase useCase;

    @Test
    void deveCriarPecaComSucesso() {
        Peca peca = new Peca("Pastilha", "FAB-123", BigDecimal.valueOf(120), 10);

        when(repository.salvar(peca)).thenReturn(peca);

        Peca resultado = useCase.executar(peca);

        assertNotNull(resultado);
        assertEquals("Pastilha", resultado.getNome());

        verify(repository).salvar(peca);
    }

    @Test
    void devePropagarExcecaoQuandoRepositoryFalhar() {
        Peca peca = new Peca("Pastilha", "FAB-123", BigDecimal.valueOf(120), 10);

        when(repository.salvar(peca)).thenThrow(new RuntimeException("Erro ao salvar"));

        assertThrows(RuntimeException.class, () -> useCase.executar(peca));

        verify(repository).salvar(peca);
    }
}