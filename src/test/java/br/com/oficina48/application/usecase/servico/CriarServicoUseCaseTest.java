package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CriarServicoUseCaseTest {

    @Mock
    private ServicoRepository repository;

    @InjectMocks
    private CriarServicoUseCase useCase;

    @Test
    void deveCriarServicoComSucesso() {
        Servico servico = new Servico("Troca de óleo", "Troca completa", BigDecimal.valueOf(150));

        when(repository.save(servico)).thenReturn(servico);

        Servico resultado = useCase.executar(servico);

        assertNotNull(resultado);
        assertEquals("Troca de óleo", resultado.getNome());
        verify(repository).save(servico);
    }

    @Test
    void devePropagarExcecaoQuandoRepositoryFalhar() {
        Servico servico = new Servico("Troca de óleo", "Troca completa", BigDecimal.valueOf(150));

        when(repository.save(servico)).thenThrow(new RuntimeException("Erro ao salvar"));

        assertThrows(RuntimeException.class, () -> useCase.executar(servico));

        verify(repository).save(servico);
    }
}