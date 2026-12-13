package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.request.ConfirmarEmailRequest;
import com.gencand.gencand_api.dto.request.AlterarEmailRequest;
import com.gencand.gencand_api.dto.request.LoginRequest;
import com.gencand.gencand_api.dto.request.ReenviarConfirmacaoRequest;
import com.gencand.gencand_api.dto.response.LoginResponse;
import com.gencand.gencand_api.service.AutenticacaoService;
import com.gencand.gencand_api.service.ConfirmacaoEmailService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AutenticacaoController {
    private final AutenticacaoService autenticacaoService;
    private final ConfirmacaoEmailService confirmacaoEmailService;

    public AutenticacaoController(AutenticacaoService autenticacaoService,
                                  ConfirmacaoEmailService confirmacaoEmailService) {
        this.autenticacaoService = autenticacaoService;
        this.confirmacaoEmailService = confirmacaoEmailService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                                HttpServletRequest httpRequest) {
        return ResponseEntity.ok(autenticacaoService.autenticar(
            request.email(), request.senha(), httpRequest.getRemoteAddr()));
    }

    @PostMapping("/change-email")
    public ResponseEntity<Map<String, String>> alterarEmail(@AuthenticationPrincipal UUID usuarioId,
        @Valid @RequestBody AlterarEmailRequest request, HttpServletRequest httpRequest) {
        confirmacaoEmailService.solicitarAlteracaoEmail(usuarioId, request.email(), httpRequest.getRemoteAddr());
        return ResponseEntity.accepted().body(Map.of("mensagem",
            "Enviamos um link para o novo endereço. Seu e-mail atual continuará ativo até a confirmação."));
    }

    @PostMapping("/confirm-email")
    public ResponseEntity<Map<String, String>> confirmar(@Valid @RequestBody ConfirmarEmailRequest request) {
        confirmacaoEmailService.confirmar(request.token());
        return ResponseEntity.ok(Map.of("mensagem", "E-mail confirmado. Você já pode entrar no GenCand."));
    }

    @PostMapping("/resend-confirmation")
    public ResponseEntity<Map<String, String>> reenviar(@Valid @RequestBody ReenviarConfirmacaoRequest request,
                                                          HttpServletRequest httpRequest) {
        confirmacaoEmailService.reenviar(request.email(), httpRequest.getRemoteAddr());
        return ResponseEntity.ok(Map.of("mensagem",
            "Se houver uma conta pendente para esse e-mail, enviaremos um novo link de confirmação."));
    }
}