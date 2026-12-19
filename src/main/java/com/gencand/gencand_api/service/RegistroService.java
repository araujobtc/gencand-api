package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.Plataforma;
import com.gencand.gencand_api.entity.Usuario;
import com.gencand.gencand_api.repository.PlataformaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final ConfirmacaoEmailService confirmacaoEmail;
    private final PlataformaRepository plataformas;

    public RegistroService(UsuarioRepository usuarios, PasswordEncoder encoder,
                           ConfirmacaoEmailService confirmacaoEmail, PlataformaRepository plataformas) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.confirmacaoEmail = confirmacaoEmail;
        this.plataformas = plataformas;
    }

    @Transactional
    public void registrar(String nome, String email, String senha, String ipOrigem) {
        String nomeNormalizado = nome.trim().replaceAll("\\s+", " ");
        if (nomeNormalizado.length() < 2 || nomeNormalizado.length() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome deve ter entre 2 e 10 caracteres.");
        }
        String normalizado = email.trim().toLowerCase(Locale.ROOT);
        var existente = usuarios.findByEmailIgnoreCase(normalizado);
        if (existente.isPresent()) {
            if (!existente.get().isEmailConfirmado()) {
                confirmacaoEmail.reenviar(normalizado, ipOrigem);
            }
            return;
        }

        Usuario usuario = usuarios.save(new Usuario(nomeNormalizado, normalizado, encoder.encode(senha)));
        criarPlataformasPadrao(usuario);
        confirmacaoEmail.enviarConfirmacao(usuario, ipOrigem);
    }

    /** Compatibilidade com chamadas internas antigas; novos cadastros devem informar o nome. */
    @Transactional
    public void registrar(String email, String senha, String ipOrigem) {
        registrar("Usuário", email, senha, ipOrigem);
    }

    private void criarPlataformasPadrao(Usuario usuario) {
        List<String[]> padrao = List.of(
            new String[]{"Gupy", "gupy.io"},
            new String[]{"LinkedIn", "linkedin.com"},
            new String[]{"Vagas.com", "vagas.com.br"},
            new String[]{"Glassdoor", "glassdoor.com"},
            new String[]{"Indeed", "indeed.com"},
            new String[]{"InHire", "inhire.com.br"}
        );
        for (String[] dados : padrao) {
            Plataforma plataforma = new Plataforma();
            plataforma.setUsuario(usuario);
            plataforma.setNome(dados[0]);
            plataforma.setDominio(dados[1]);
            plataforma.setLink("https://" + dados[1]);
            plataformas.save(plataforma);
        }
    }
}
