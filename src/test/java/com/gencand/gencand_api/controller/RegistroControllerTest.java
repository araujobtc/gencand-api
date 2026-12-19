package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.request.RegistroRequest;
import com.gencand.gencand_api.service.RegistroService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegistroControllerTest {
    @Test
    void cadastroSempreRetornaAceitoComMensagemGenerica() {
        RegistroService service = mock(RegistroService.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("192.0.2.10");
        RegistroController controller = new RegistroController(service);

        ResponseEntity<Map<String, String>> response = controller.registrar(
            new RegistroRequest("Pessoa Usuária", "pessoa@example.com", "senha-segura"), request);

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertEquals("Se os dados forem válidos, enviaremos um link para confirmar seu e-mail.",
            response.getBody().get("mensagem"));
        verify(service).registrar("Pessoa Usuária", "pessoa@example.com", "senha-segura", "192.0.2.10");
    }
}
