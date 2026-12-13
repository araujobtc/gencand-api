package com.gencand.gencand_api.service;

import com.gencand.gencand_api.repository.TentativaLoginRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TentativaLoginServiceTest {
    @Mock
    private TentativaLoginRepository repository;

    @InjectMocks
    private TentativaLoginService service;

    @Test
    void naoBloqueiaQuandoNaoHaTentativasRegistradas() {
        when(repository.findById(anyString())).thenReturn(Optional.empty());

        assertFalse(service.estaBloqueado("pessoa@example.com", "192.0.2.10"));
    }

    @Test
    void registraLimitesIndependentesParaContaEIp() {
        service.registrarFalha("pessoa@example.com", "192.0.2.10");

        verify(repository).registrarFalha(anyString(), eq(5));
        verify(repository).registrarFalha(anyString(), eq(20));
    }

    @Test
    void limpaAsDuasChavesQuandoLoginTemSucesso() {
        service.limpar("pessoa@example.com", "192.0.2.10");

        verify(repository).limpar(argThat(chaves -> chaves.size() == 2));
    }
}