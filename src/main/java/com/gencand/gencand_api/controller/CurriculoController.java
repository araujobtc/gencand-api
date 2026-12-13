package com.gencand.gencand_api.controller;
import com.gencand.gencand_api.dto.response.CurriculoResponse;
import com.gencand.gencand_api.entity.Curriculo;
import com.gencand.gencand_api.service.CurriculoService;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
@RestController @RequestMapping("/api/curriculos")
public class CurriculoController {
 private final CurriculoService service; public CurriculoController(CurriculoService s){service=s;}
 @GetMapping public List<CurriculoResponse> listar(@AuthenticationPrincipal UUID uid){return service.listar(uid);}
 @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public ResponseEntity<CurriculoResponse> enviar(@AuthenticationPrincipal UUID uid,@RequestPart("nome") String nome,@RequestPart("arquivo") MultipartFile arquivo){return ResponseEntity.status(HttpStatus.CREATED).body(service.enviar(uid,nome,arquivo));}
 @GetMapping("/{id}/download") public ResponseEntity<byte[]> baixar(@AuthenticationPrincipal UUID uid,@PathVariable UUID id){Curriculo c=service.baixar(uid,id);return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename("curriculo-"+c.getId()+".pdf").build().toString()).body(c.getArquivo());}
 @PutMapping("/{id}/principal") public CurriculoResponse principal(@AuthenticationPrincipal UUID uid,@PathVariable UUID id){return service.principal(uid,id);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@AuthenticationPrincipal UUID uid,@PathVariable UUID id){service.excluir(uid,id);return ResponseEntity.noContent().build();}
}