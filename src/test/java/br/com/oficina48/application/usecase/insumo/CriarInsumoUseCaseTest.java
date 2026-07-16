package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CriarInsumoUseCaseTest {

    @Mock
    private InsumoRepository repository;

    @InjectMocks
    private CriarInsumoUseCase useCase;

    @Test
    void deveCriarInsumoComSucesso() {
        Insumo insumo = mock(Insumo.class);

        when(repository.salvar(insumo)).thenReturn(insumo);

        Insumo resultado = useCase.executar(insumo);

        assertNotNull(resultado);
        verify(repository).salvar(insumo);
    }

    @Test
    void devePropagarExcecaoQuandoRepositoryFalhar() {
        Insumo insumo = mock(Insumo.class);

        when(repository.salvar(insumo)).thenThrow(new RuntimeException("Erro ao salvar"));

        assertThrows(RuntimeException.class, () -> useCase.executar(insumo));

        verify(repository).salvar(insumo);
    }
}