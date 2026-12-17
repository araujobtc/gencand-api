package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.Usuario;
import com.gencand.gencand_api.repository.PlataformaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistroServiceTest {
    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private PasswordEncoder encoder;
    @Mock
    private ConfirmacaoEmailService confirmacaoEmail;
    @Mock
    private PlataformaRepository plataformas;
    @InjectMocks
    private RegistroService service;

    @Test
    void contaExistenteNaoConfirmadaRecebeNovoLink() {
        Usuario usuario = new Usuario("pessoa@example.com", "hash");
        when(usuarios.findByEmailIgnoreCase("pessoa@example.com")).thenReturn(Optional.of(usuario));

        service.registrar(" Pessoa@Example.com ", "senha-segura", "192.0.2.10");

        verify(confirmacaoEmail).reenviar("pessoa@example.com", "192.0.2.10");
        verify(usuarios, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void contaExistenteConfirmadaNaoRecebeNovoLink() {
        Usuario usuario = new Usuario("pessoa@example.com", "hash");
        usuario.setEmailConfirmado(true);
        when(usuarios.findByEmailIgnoreCase("pessoa@example.com")).thenReturn(Optional.of(usuario));

        service.registrar("pessoa@example.com", "senha-segura", "192.0.2.10");

        verify(confirmacaoEmail, never()).reenviar(org.mockito.ArgumentMatchers.anyString(),
            org.mockito.ArgumentMatchers.anyString());
        verify(usuarios, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
