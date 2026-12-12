package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.response.LoginResponse;
import com.gencand.gencand_api.entity.Usuario;
import com.gencand.gencand_api.repository.UsuarioRepository;
import com.gencand.gencand_api.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AutenticacaoService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AutenticacaoService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse autenticar(String email, String senha) {
        String normalizado = email.trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarios.findByEmailIgnoreCase(normalizado)
            .orElseThrow(this::credenciaisInvalidas);
        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            throw credenciaisInvalidas();
        }
        if (!usuario.isEmailConfirmado()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Confirme seu e-mail antes de entrar. Se necessário, solicite um novo link de confirmação.");
        }
        return new LoginResponse(jwtService.gerarToken(usuario.getId(), usuario.getEmail()),
            "Bearer", jwtService.getExpirationMs() / 1000);
    }

    private ResponseStatusException credenciaisInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
    }
}
