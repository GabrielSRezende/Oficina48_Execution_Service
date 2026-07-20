package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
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
class ExcluirServicoUseCaseTest {

    @Mock
    private ServicoRepository repository;

    @Mock
    private BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    @InjectMocks
    private ExcluirServicoUseCase useCase;

    @Test
    void deveExcluirServicoComSucesso() {
        Long id = 1L;
        Servico servico = new Servico("Balanceamento", "Balanceamento de rodas", BigDecimal.valueOf(80));

        when(buscarServicoPorIdUseCase.executar(id)).thenReturn(servico);

        useCase.executar(id);

        verify(buscarServicoPorIdUseCase).executar(id);
        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void devePropagarExcecaoQuandoServicoNaoForEncontrado() {
        Long id = 99L;

        doThrow(new EntityNotFoundException(String.format("Serviço com id [%d] não encontrado", id)))
                .when(buscarServicoPorIdUseCase).executar(id);

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(id));

        verify(repository, never()).deleteById(anyLong());
    }
}