package com.gencand.gencand_api.controller;
import com.gencand.gencand_api.dto.request.*;
import com.gencand.gencand_api.service.RecuperacaoSenhaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class RecuperacaoSenhaController {
 private final RecuperacaoSenhaService service;public RecuperacaoSenhaController(RecuperacaoSenhaService s){service=s;}
 @PostMapping("/forgot-password") public ResponseEntity<Map<String,String>> solicitar(@Valid @RequestBody SolicitarRecuperacaoRequest r,HttpServletRequest h){service.solicitar(r.email(),h.getRemoteAddr());return ResponseEntity.ok(Map.of("mensagem","Se existir uma conta confirmada para esse e-mail, enviaremos instruções de recuperação."));}
 @PostMapping("/reset-password") public ResponseEntity<Map<String,String>> redefinir(@Valid @RequestBody RedefinirSenhaRequest r){service.redefinir(r.token(),r.novaSenha());return ResponseEntity.ok(Map.of("mensagem","Senha alterada com sucesso. Faça login com a nova senha."));}
}