package com.gencand.gencand_api.service;

import com.gencand.gencand_api.repository.CurriculoRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CurriculoServiceTest {
    @Test
    void usuarioNaoConsegueBaixarCurriculoDeOutraConta() {
        CurriculoRepository curriculos = mock(CurriculoRepository.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        CurriculoService service = new CurriculoService(curriculos, usuarios);
        UUID usuarioId = UUID.randomUUID();
        UUID curriculoDeOutraPessoa = UUID.randomUUID();

        when(curriculos.findByIdAndUsuarioId(curriculoDeOutraPessoa, usuarioId))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
            () -> service.baixar(usuarioId, curriculoDeOutraPessoa));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
