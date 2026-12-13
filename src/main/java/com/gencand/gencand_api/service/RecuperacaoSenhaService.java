package com.gencand.gencand_api.service;
import com.gencand.gencand_api.entity.*;
import com.gencand.gencand_api.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
@Service
public class RecuperacaoSenhaService {
 private static final TipoTokenUsuario TIPO=TipoTokenUsuario.RECUPERAR_SENHA;
 private final UsuarioRepository usuarios;private final TokenUsuarioRepository tokens;private final PasswordEncoder encoder;private final EmailService email;private final String frontend;private final SecureRandom random=new SecureRandom();
 public RecuperacaoSenhaService(UsuarioRepository u,TokenUsuarioRepository t,PasswordEncoder p,EmailService e,@Value("${app.email.frontend-url}") String f){usuarios=u;tokens=t;encoder=p;email=e;frontend=f;}
 @Transactional public void solicitar(String endereco,String ip){
  String origem=ip==null||ip.isBlank()?"unknown":ip;Instant agora=Instant.now();
  if(tokens.countByIpOrigemAndTipoAndCriadoEmAfter(origem,TIPO,agora.minus(Duration.ofHours(1)))>=5)return;
  usuarios.findByEmailIgnoreCase(endereco.trim().toLowerCase(Locale.ROOT)).filter(Usuario::isEmailConfirmado).ifPresent(u->{
   if(tokens.countByUsuarioIdAndTipoAndCriadoEmAfter(u.getId(),TIPO,agora.minus(Duration.ofHours(1)))>=3)return;
   byte[] bytes=new byte[32];random.nextBytes(bytes);String puro=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
   tokens.findByUsuarioIdAndTipoAndUsadoFalse(u.getId(),TIPO).forEach(t->t.setUsado(true));
   tokens.save(new TokenUsuario(u,TIPO,hash(puro),agora.plus(Duration.ofMinutes(15)),origem,agora));
   String link=frontend.replaceAll("/+$","")+"/redefinir-senha?token="+puro;
   email.enviar(u.getEmail(),"Recuperação de senha - GenCand","Recebemos um pedido para redefinir sua senha.\n\n"+link+"\n\nO link expira em 15 minutos e só pode ser usado uma vez. Se não foi você, ignore esta mensagem.");
  });
 }
 @Transactional public void redefinir(String puro,String novaSenha){
  TokenUsuario token=tokens.findByTokenHashAndTipoAndUsadoFalse(hash(puro),TIPO).filter(t->t.getExpiraEm().isAfter(Instant.now())).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Link de recuperação inválido ou expirado."));
  Usuario u=token.getUsuario();u.setSenhaHash(encoder.encode(novaSenha));u.incrementarVersaoToken();usuarios.save(u);
  tokens.findByUsuarioIdAndTipoAndUsadoFalse(u.getId(),TIPO).forEach(t->t.setUsado(true));
 }
 private String hash(String v){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(v.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException("Falha ao gerar hash do token.",e);}}
}