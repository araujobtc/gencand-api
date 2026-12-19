package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.TipoTokenUsuario;
import com.gencand.gencand_api.entity.TokenUsuario;
import com.gencand.gencand_api.entity.Usuario;
import com.gencand.gencand_api.repository.TokenUsuarioRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientException;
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
import java.util.UUID;

@Service
public class ConfirmacaoEmailService {
    private static final Logger log = LoggerFactory.getLogger(ConfirmacaoEmailService.class);
    private static final TipoTokenUsuario TIPO_CONFIRMACAO = TipoTokenUsuario.CONFIRMAR_EMAIL;
    private static final TipoTokenUsuario TIPO_ALTERACAO = TipoTokenUsuario.ALTERAR_EMAIL;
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
        emitir(usuario, ipOrigem, TIPO_CONFIRMACAO, usuario.getEmail(),
            "Confirme seu e-mail - GenCand", "Confirme seu endereço de e-mail para ativar sua conta no GenCand.");
    }

    @Transactional
    public void reenviar(String email, String ipOrigem) {
        usuarios.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT))
            .filter(usuario -> !usuario.isEmailConfirmado())
            .ifPresent(usuario -> {
                try {
                    enviarConfirmacao(usuario, ipOrigem);
                } catch (ResponseStatusException exception) {
                    if (exception.getStatusCode().value() != HttpStatus.TOO_MANY_REQUESTS.value()) throw exception;
                } catch (RestClientException | IllegalStateException exception) {
                    // Falha do provedor (Brevo) ou configuração ausente: registra a causa, sem expor ao cliente.
                    log.warn("Não foi possível reenviar a confirmação de e-mail.", exception);
                }
            });
    }

    @Transactional
    public void solicitarAlteracaoEmail(UUID usuarioId, String novoEmail, String ipOrigem) {
        Usuario usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conta não encontrada."));
        String normalizado = novoEmail.trim().toLowerCase(Locale.ROOT);
        if (normalizado.equalsIgnoreCase(usuario.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um e-mail diferente do atual.");
        }
        if (usuarios.existsByEmailIgnoreCase(normalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail já está associado a outra conta.");
        }
        usuario.setEmailPendente(normalizado);
        usuarios.save(usuario);
        emitir(usuario, ipOrigem, TIPO_ALTERACAO, normalizado,
            "Confirme seu novo e-mail - GenCand",
            "Confirme a alteração do endereço de e-mail da sua conta GenCand. Seu endereço atual continuará ativo até a confirmação.");
    }

    @Transactional
    public void confirmar(String tokenPuro) {
        String hash = hash(tokenPuro);
        TokenUsuario token = tokens.findByTokenHashAndTipoAndUsadoFalse(hash, TIPO_CONFIRMACAO)
            .or(() -> tokens.findByTokenHashAndTipoAndUsadoFalse(hash, TIPO_ALTERACAO))
            .filter(t -> t.getExpiraEm().isAfter(Instant.now()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Link de confirmação inválido ou expirado."));
        Usuario usuario = token.getUsuario();
        if (token.getTipo() == TIPO_ALTERACAO) {
            String pendente = usuario.getEmailPendente();
            if (pendente == null || pendente.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitação de alteração inválida ou expirada.");
            }
            if (usuarios.existsByEmailIgnoreCase(pendente)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Este e-mail já está associado a outra conta. Solicite a alteração com outro endereço.");
            }
            usuario.setEmail(pendente);
            usuario.setEmailPendente(null);
        }
        usuario.setEmailConfirmado(true);
        usuarios.save(usuario);
        tokens.findByUsuarioIdAndTipoAndUsadoFalse(usuario.getId(), token.getTipo())
            .forEach(t -> t.setUsado(true));
    }

    private void emitir(Usuario usuario, String ipOrigem, TipoTokenUsuario tipo,
                       String destinatario, String assunto, String introducao) {
        Instant agora = Instant.now();
        Instant desde = agora.minus(JANELA_LIMITE);
        String ip = ipOrigem == null || ipOrigem.isBlank() ? "unknown" : ipOrigem;
        if (tokens.countByIpOrigemAndTipoAndCriadoEmAfter(ip, tipo, desde) >= LIMITE_IP
            || tokens.countByUsuarioIdAndTipoAndCriadoEmAfter(usuario.getId(), tipo, desde) >= LIMITE_USUARIO) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                "Limite de envio atingido. Tente novamente mais tarde.");
        }
        tokens.findByUsuarioIdAndTipoAndUsadoFalse(usuario.getId(), tipo).forEach(t -> t.setUsado(true));
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String tokenPuro = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new TokenUsuario(usuario, tipo, hash(tokenPuro), agora.plus(VALIDADE), ip, agora));
        String link = frontendUrl.replaceAll("/+$", "") + "/confirmar-email?token=" + tokenPuro;
        String mensagem = "Olá!\n\n" + introducao + "\n\n" + link
            + "\n\nEste link expira em 24 horas e só pode ser usado uma vez. "
            + "Se você não solicitou esta operação, ignore esta mensagem.";
        emailService.enviar(destinatario, assunto, mensagem);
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
