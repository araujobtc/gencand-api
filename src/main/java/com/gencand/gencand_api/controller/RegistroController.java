package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.request.RegistroRequest;
import com.gencand.gencand_api.service.RegistroService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class RegistroController {
    private static final String MENSAGEM_CADASTRO =
        "Se os dados forem válidos, enviaremos um link para confirmar seu e-mail.";

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registrar(@Valid @RequestBody RegistroRequest request,
                                                          HttpServletRequest httpRequest) {
        registroService.registrar(request.nome(), request.email(), request.senha(),
            httpRequest.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
            .body(Map.of("mensagem", MENSAGEM_CADASTRO));
    }
}
