package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.Usuario;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;

@Service
public class RegistroService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final ConfirmacaoEmailService confirmacaoEmail;

    public RegistroService(UsuarioRepository usuarios, PasswordEncoder encoder,
                           ConfirmacaoEmailService confirmacaoEmail) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.confirmacaoEmail = confirmacaoEmail;
    }

    @Transactional
    public void registrar(String email, String senha, String ipOrigem) {
        String normalizado = email.trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByEmailIgnoreCase(normalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }
        Usuario usuario = usuarios.save(new Usuario(normalizado, encoder.encode(senha)));
        confirmacaoEmail.enviarConfirmacao(usuario, ipOrigem);
    }
}
