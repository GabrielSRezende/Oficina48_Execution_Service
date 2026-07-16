package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListarServicoUseCaseTest {

    @Mock
    private ServicoRepository repository;

    @InjectMocks
    private ListarServicoUseCase useCase;

    @Test
    void deveListarServicosComSucesso() {
        Servico servico = new Servico("Diagnóstico", "Diagnóstico completo", BigDecimal.valueOf(100));

        when(repository.findAll()).thenReturn(List.of(servico));

        List<Servico> resultado = useCase.executar();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Diagnóstico", resultado.get(0).getNome());

        verify(repository).findAll();
    }

    @Test
    void devePropagarExcecaoQuandoRepositoryFalhar() {
        when(repository.findAll()).thenThrow(new RuntimeException("Erro ao listar"));

        assertThrows(RuntimeException.class, () -> useCase.executar());

        verify(repository).findAll();
    }
}