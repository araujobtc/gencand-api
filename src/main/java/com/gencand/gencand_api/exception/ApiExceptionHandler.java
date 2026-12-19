package com.gencand.gencand_api.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacao(MethodArgumentNotValidException exception) {
        Map<String, String> campos = exception.getBindingResult().getFieldErrors().stream()
            .collect(Collectors.toMap(FieldError::getField,
                erro -> erro.getDefaultMessage() == null ? "Valor inválido." : erro.getDefaultMessage(),
                (anterior, atual) -> anterior, LinkedHashMap::new));
        return resposta(HttpStatus.BAD_REQUEST, "Dados inválidos.", Map.of("campos", campos));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> status(ResponseStatusException exception) {
        HttpStatusCode status = exception.getStatusCode();
        String mensagem = exception.getReason() == null ? "Não foi possível concluir a solicitação." : exception.getReason();
        return resposta(status, mensagem, Map.of());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> uploadExcedido(MaxUploadSizeExceededException exception) {
        return resposta(HttpStatus.PAYLOAD_TOO_LARGE,
            "O arquivo enviado excede o limite permitido de tamanho.", Map.of());
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<Map<String, Object>> parteObrigatoriaAusente(
        MissingServletRequestPartException exception
    ) {
        return resposta(HttpStatus.BAD_REQUEST,
            "Parte obrigatória ausente no formulário: " + exception.getRequestPartName(), Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> corpo(HttpMessageNotReadableException exception) {
        return resposta(HttpStatus.BAD_REQUEST, "O corpo da requisição está ausente ou em formato inválido.", Map.of());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> parametroAusente(MissingServletRequestParameterException exception) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetro obrigatório ausente: " + exception.getParameterName(), Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> tipoInvalido(MethodArgumentTypeMismatchException exception) {
        return resposta(HttpStatus.BAD_REQUEST, "Um parâmetro possui formato inválido: " + exception.getName(), Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> metodoNaoSuportado(HttpRequestMethodNotSupportedException exception) {
        return resposta(HttpStatus.METHOD_NOT_ALLOWED, "Método HTTP não permitido para este recurso.", Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> midiaNaoSuportada(HttpMediaTypeNotSupportedException exception) {
        return resposta(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de conteúdo não suportado.", Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> naoEncontrado(NoResourceFoundException exception) {
        return resposta(HttpStatus.NOT_FOUND, "Recurso não encontrado.", Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> conflito(DataIntegrityViolationException exception) {
        log.warn("Violação de integridade de dados: {}", exception.getMostSpecificCause().getMessage());
        return resposta(HttpStatus.CONFLICT, "A operação viola uma regra de integridade dos dados.", Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> inesperado(Exception exception) {
        log.error("Erro inesperado ao processar requisição.", exception);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocorreu um erro interno. Tente novamente mais tarde.", Map.of());
    }

    private ResponseEntity<Map<String, Object>> resposta(
        HttpStatusCode status, String mensagem, Map<String, Object> extra
    ) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("erro", HttpStatus.valueOf(status.value()).getReasonPhrase());
        body.put("mensagem", mensagem);
        body.putAll(extra);
        return ResponseEntity.status(status).body(body);
    }
}
