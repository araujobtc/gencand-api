package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.Usuario;
import com.gencand.gencand_api.repository.UsuarioRepository;
import com.gencand.gencand_api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {
    @Mock private UsuarioRepository usuarios;
    @Mock private org.springframework.security.crypto.password.PasswordEncoder encoder;
    @Mock private JwtService jwtService;
    @Mock private TentativaLoginService tentativas;
    @InjectMocks private AutenticacaoService service;

    @Test
    void autenticaContaConfirmadaEEmiteTokenComVersaoAtual() {
        Usuario usuario = new Usuario("pessoa@example.com", "hash");
        usuario.setEmailConfirmado(true);
        when(tentativas.estaBloqueado("pessoa@example.com", "192.0.2.1")).thenReturn(false);
        when(usuarios.findByEmailIgnoreCase("pessoa@example.com")).thenReturn(Optional.of(usuario));
        when(encoder.matches("senha-segura", "hash")).thenReturn(true);
        when(jwtService.gerarToken(any(), eq("pessoa@example.com"), eq(0))).thenReturn("jwt-gerado");
        when(jwtService.getExpirationMs()).thenReturn(3_600_000L);

        var resposta = service.autenticar(" Pessoa@Example.com ", "senha-segura", "192.0.2.1");

        assertEquals("jwt-gerado", resposta.accessToken());
        assertEquals("Bearer", resposta.tokenType());
        assertEquals(3600, resposta.expiresIn());
        verify(tentativas).limpar("pessoa@example.com", "192.0.2.1");
    }

    @Test
    void registraFalhaAntesDeRetornarCredenciaisInvalidas() {
        when(tentativas.estaBloqueado("pessoa@example.com", "192.0.2.1")).thenReturn(false);
        when(usuarios.findByEmailIgnoreCase("pessoa@example.com")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
            () -> service.autenticar("pessoa@example.com", "senha-errada", "192.0.2.1"));

        verify(tentativas).registrarFalha("pessoa@example.com", "192.0.2.1");
        verify(tentativas, never()).limpar(anyString(), anyString());
    }

    @Test
    void bloqueiaAutenticacaoAntesDeConsultarUsuario() {
        when(tentativas.estaBloqueado("pessoa@example.com", "192.0.2.1")).thenReturn(true);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.autenticar("pessoa@example.com", "senha", "192.0.2.1"));

        assertEquals(429, erro.getStatusCode().value());
        verifyNoInteractions(usuarios, encoder, jwtService);
    }
}
