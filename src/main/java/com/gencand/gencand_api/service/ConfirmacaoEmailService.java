package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.TipoTokenUsuario;
import com.gencand.gencand_api.entity.TokenUsuario;
import com.gencand.gencand_api.entity.Usuario;
import com.gencand.gencand_api.repository.TokenUsuarioRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class ConfirmacaoEmailService {
    private static final Logger log = LoggerFactory.getLogger(ConfirmacaoEmailService.class);
    private static final TipoTokenUsuario TIPO = TipoTokenUsuario.CONFIRMAR_EMAIL;
    private static final Duration VALIDADE = Duration.ofHours(24);
    private static final Duration JANELA_LIMITE = Duration.ofHours(1);
    private static final int LIMITE_IP = 5;
    private static final int LIMITE_USUARIO = 3;
    private final UsuarioRepository usuarios;
    private final TokenUsuarioRepository tokens;
    private final EmailService emailService;
    private final String frontendUrl;
    private final SecureRandom random = new SecureRandom();

    public ConfirmacaoEmailService(UsuarioRepository usuarios, TokenUsuarioRepository tokens,
        EmailService emailService, @Value("${app.email.frontend-url}") String frontendUrl) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.emailService = emailService;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public void enviarConfirmacao(Usuario usuario, String ipOrigem) {
        emitir(usuario, ipOrigem);
    }

    @Transactional
    public void reenviar(String email, String ipOrigem) {
        usuarios.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT))
            .filter(usuario -> !usuario.isEmailConfirmado())
            .ifPresent(usuario -> {
                try {
                    emitir(usuario, ipOrigem);
                } catch (ResponseStatusException exception) {
                    if (exception.getStatusCode().value() != HttpStatus.TOO_MANY_REQUESTS.value()) throw exception;
                } catch (MailException exception) {
                    log.warn("Não foi possível reenviar a confirmação de e-mail.");
                }
            });
    }

    @Transactional
    public void confirmar(String tokenPuro) {
        String hash = hash(tokenPuro);
        TokenUsuario token = tokens.findByTokenHashAndTipoAndUsadoFalse(hash, TIPO)
            .filter(t -> t.getExpiraEm().isAfter(Instant.now()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Link de confirmação inválido ou expirado."));
        Usuario usuario = token.getUsuario();
        usuario.setEmailConfirmado(true);
        usuarios.save(usuario);
        tokens.findByUsuarioIdAndTipoAndUsadoFalse(usuario.getId(), TIPO)
            .forEach(t -> t.setUsado(true));
    }

    private void emitir(Usuario usuario, String ipOrigem) {
        Instant agora = Instant.now();
        Instant desde = agora.minus(JANELA_LIMITE);
        String ip = ipOrigem == null || ipOrigem.isBlank() ? "unknown" : ipOrigem;
        if (tokens.countByIpOrigemAndTipoAndCriadoEmAfter(ip, TIPO, desde) >= LIMITE_IP
            || tokens.countByUsuarioIdAndTipoAndCriadoEmAfter(usuario.getId(), TIPO, desde) >= LIMITE_USUARIO) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                "Limite de envio de confirmação atingido. Tente novamente mais tarde.");
        }

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String tokenPuro = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        TokenUsuario token = new TokenUsuario(usuario, TIPO, hash(tokenPuro),
            agora.plus(VALIDADE), ip, agora);
        tokens.save(token);

        String link = frontendUrl.replaceAll("/+$", "") + "/confirmar-email?token=" + tokenPuro;
        String mensagem = "Olá!\n\nConfirme seu endereço de e-mail para ativar sua conta no GenCand.\n\n" +
            link + "\n\nEste link expira em 24 horas e só pode ser usado uma vez. " +
            "Se você não criou uma conta, ignore esta mensagem.";
        emailService.enviar(usuario.getEmail(), "Confirme seu e-mail - GenCand", mensagem);
    }

    private String hash(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível gerar o hash do token.", exception);
        }
    }
}
