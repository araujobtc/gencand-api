package com.gencand.gencand_api.service;
import com.gencand.gencand_api.dto.response.CurriculoResponse;
import com.gencand.gencand_api.entity.*;
import com.gencand.gencand_api.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.util.*;
@Service
public class CurriculoService {
 private static final long MAX=5L*1024*1024;
 private final CurriculoRepository curriculos; private final UsuarioRepository usuarios;
 public CurriculoService(CurriculoRepository c,UsuarioRepository u){curriculos=c;usuarios=u;}
 @Transactional(readOnly=true) public List<CurriculoResponse> listar(UUID uid){return curriculos.findAllByUsuarioIdOrderByNomeAsc(uid).stream().map(this::dto).toList();}
 @Transactional public CurriculoResponse enviar(UUID uid,String nome,MultipartFile arquivo){
  if(nome==null||nome.isBlank()||nome.trim().length()>180)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Informe um nome de até 180 caracteres.");
  if(arquivo==null||arquivo.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Selecione um arquivo PDF.");
  if(arquivo.getSize()>MAX)throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"O arquivo deve ter no máximo 5 MB.");
  if(!"application/pdf".equalsIgnoreCase(arquivo.getContentType()))throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Somente arquivos PDF são aceitos.");
  try{byte[] b=arquivo.getBytes();if(b.length<5||b[0]!='%'||b[1]!='P'||b[2]!='D'||b[3]!='F'||b[4]!='-')throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"O conteúdo enviado não é um PDF válido.");
   Usuario u=usuarios.findById(uid).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
   return dto(curriculos.save(new Curriculo(u,nome.trim(),b)));
  }catch(IOException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Não foi possível ler o arquivo enviado.");}
 }
 @Transactional(readOnly=true) public Curriculo baixar(UUID uid,UUID id){return curriculos.findByIdAndUsuarioId(id,uid).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Currículo não encontrado."));}
 @Transactional public CurriculoResponse principal(UUID uid,UUID id){
  Curriculo alvo=curriculos.findByIdAndUsuarioId(id,uid).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Currículo não encontrado."));
  curriculos.findByUsuarioIdAndPrincipalTrue(uid).ifPresent(atual->atual.setPrincipal(false));
  curriculos.flush();
  alvo.setPrincipal(true);
  return dto(alvo);
 }
 @Transactional public void excluir(UUID uid,UUID id){curriculos.delete(baixar(uid,id));}
 private CurriculoResponse dto(Curriculo c){return new CurriculoResponse(c.getId(),c.getNome(),c.isPrincipal());}
}