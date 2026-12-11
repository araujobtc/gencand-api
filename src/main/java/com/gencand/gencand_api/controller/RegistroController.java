package com.gencand.gencand_api.controller;
import com.gencand.gencand_api.dto.request.RegistroRequest;
import com.gencand.gencand_api.service.RegistroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class RegistroController {
 private final RegistroService registroService;
 public RegistroController(RegistroService registroService){this.registroService=registroService;}
 @PostMapping("/register")
 public ResponseEntity<Map<String,String>> registrar(@Valid @RequestBody RegistroRequest request){
  registroService.registrar(request.email(),request.senha());
  return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("mensagem","Conta criada com sucesso."));
 }
}