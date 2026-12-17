package com.gencand.gencand_api.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {
    @Test
    void parteMultipartObrigatoriaAusenteRetornaBadRequest() {
        ApiExceptionHandler handler = new ApiExceptionHandler();

        ResponseEntity<?> response = handler.parteObrigatoriaAusente(
            new MissingServletRequestPartException("arquivo"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
