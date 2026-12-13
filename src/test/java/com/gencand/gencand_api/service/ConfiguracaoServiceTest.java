package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.AtualizarConfiguracaoRequest;
import com.gencand.gencand_api.entity.FrequenciaAlerta;
import com.gencand.gencand_api.entity.PeriodoPadrao;
import com.gencand.gencand_api.entity.Usuario;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfiguracaoServiceTest {
    @Mock private UsuarioRepository usuarios;
    @InjectMocks private ConfiguracaoService service;

    @Test
    void atualizaSomentePreferenciasInformadas() {
        UUID id = UUID.randomUUID();
        Usuario usuario = new Usuario("pessoa@example.com", "hash");
        when(usuarios.findById(id)).thenReturn(Optional.of(usuario));
        when(usuarios.save(usuario)).thenReturn(usuario);
        var request = new AtualizarConfiguracaoRequest(
            PeriodoPadrao.ANO, null, 14, null, null, null);

        var resposta = service.atualizar(id, request);

        assertEquals(PeriodoPadrao.ANO, resposta.periodoPadrao());
        assertEquals(14, resposta.diasParaParada());
        assertEquals(FrequenciaAlerta.SEMANAL, resposta.frequenciaEmail());
    }

    @Test
    void rejeitaListaVaziaDeLembretesPadrao() {
        UUID id = UUID.randomUUID();
        Usuario usuario = new Usuario("pessoa@example.com", "hash");
        when(usuarios.findById(id)).thenReturn(Optional.of(usuario));
        var request = new AtualizarConfiguracaoRequest(
            PeriodoPadrao.ANO, java.util.List.of(), null, null, null, null);

        assertThrows(ResponseStatusException.class, () -> service.atualizar(id, request));
        verify(usuarios, never()).save(any());
    }
}
