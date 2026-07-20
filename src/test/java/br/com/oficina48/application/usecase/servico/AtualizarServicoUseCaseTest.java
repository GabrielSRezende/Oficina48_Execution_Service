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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtualizarServicoUseCaseTest {

    @Mock
    private ServicoRepository servicoRepository;

    @Mock
    private BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    @InjectMocks
    private AtualizarServicoUseCase useCase;

    @Test
    void deveAtualizarServicoComSucesso() {
        Long id = 1L;

        Servico existente = new Servico("Nome antigo", "Descrição antiga", BigDecimal.valueOf(100));
        Servico novosDados = new Servico("Nome novo", "Descrição nova", BigDecimal.valueOf(200));

        when(buscarServicoPorIdUseCase.executar(id)).thenReturn(existente);
        when(servicoRepository.save(existente)).thenReturn(existente);

        Servico resultado = useCase.executar(id, novosDados);

        assertNotNull(resultado);
        assertEquals("Nome novo", resultado.getNome());
        assertEquals("Descrição nova", resultado.getDescricao());
        assertEquals(BigDecimal.valueOf(200), resultado.getPrecoBase());

        verify(buscarServicoPorIdUseCase).executar(id);
        verify(servicoRepository).save(existente);
    }

    @Test
    void devePropagarExcecaoQuandoServicoNaoForEncontrado() {
        Long id = 99L;
        Servico novosDados = new Servico("Nome novo", "Descrição nova", BigDecimal.valueOf(200));

        when(buscarServicoPorIdUseCase.executar(id))
                .thenThrow(new EntityNotFoundException("Serviço com id [%s] não encontrado", id));

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(id, novosDados));

        verify(servicoRepository, never()).save(any());
    }
}