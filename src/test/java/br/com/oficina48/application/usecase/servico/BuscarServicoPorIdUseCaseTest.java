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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuscarServicoPorIdUseCaseTest {

    @Mock
    private ServicoRepository repository;

    @InjectMocks
    private BuscarServicoPorIdUseCase useCase;

    @Test
    void deveBuscarServicoPorIdComSucesso() {
        Long id = 1L;
        Servico servico = new Servico("Alinhamento", "Alinhamento completo", BigDecimal.valueOf(120));

        when(repository.findById(id)).thenReturn(Optional.of(servico));

        Servico resultado = useCase.executar(id);

        assertNotNull(resultado);
        assertEquals("Alinhamento", resultado.getNome());
        verify(repository).findById(id);
    }

    @Test
    void deveLancarExcecaoQuandoServicoNaoForEncontrado() {
        Long id = 99L;

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(id));

        verify(repository).findById(id);
    }
}