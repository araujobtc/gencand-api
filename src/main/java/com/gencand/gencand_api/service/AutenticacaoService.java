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
import java.util.Optional;

@Service
public class AutenticacaoService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TentativaLoginService tentativas;

    public AutenticacaoService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder,
                               JwtService jwtService, TentativaLoginService tentativas) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tentativas = tentativas;
    }

    @Transactional
    public LoginResponse autenticar(String email, String senha, String ip) {
        String normalizado = email.trim().toLowerCase(Locale.ROOT);
        if (tentativas.estaBloqueado(normalizado, ip)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                "Muitas tentativas de login. Aguarde 15 minutos antes de tentar novamente.");
        }

        Optional<Usuario> encontrado = usuarios.findByEmailIgnoreCase(normalizado);
        if (encontrado.isEmpty() || !passwordEncoder.matches(senha, encontrado.get().getSenhaHash())) {
            tentativas.registrarFalha(normalizado, ip);
            throw credenciaisInvalidas();
        }

        Usuario usuario = encontrado.get();
        tentativas.limpar(normalizado, ip);
        if (!usuario.isEmailConfirmado()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Confirme seu e-mail antes de entrar. Se necessário, solicite um novo link de confirmação.");
        }

        return new LoginResponse(
            jwtService.gerarToken(usuario.getId(), usuario.getEmail(), usuario.getVersaoToken()),
            "Bearer", jwtService.getExpirationMs() / 1000);
    }

    private ResponseStatusException credenciaisInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
    }
}