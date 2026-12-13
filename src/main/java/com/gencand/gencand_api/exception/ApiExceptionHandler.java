package com.gencand.gencand_api.exception;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<Map<String,Object>> validacao(MethodArgumentNotValidException ex){
  Map<String,String> campos=ex.getBindingResult().getFieldErrors().stream().collect(Collectors.toMap(FieldError::getField,e->e.getDefaultMessage()==null?"Valor inválido.":e.getDefaultMessage(),(a,b)->a,LinkedHashMap::new));
  return resposta(HttpStatus.BAD_REQUEST,"Dados inválidos.",Map.of("campos",campos));
 }
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<Map<String,Object>> status(ResponseStatusException ex){HttpStatus s=HttpStatus.valueOf(ex.getStatusCode().value());return resposta(s,ex.getReason()==null?s.getReasonPhrase():ex.getReason(),Map.of());}
 @ExceptionHandler(HttpMessageNotReadableException.class) public ResponseEntity<Map<String,Object>> corpo(HttpMessageNotReadableException ex){return resposta(HttpStatus.BAD_REQUEST,"O corpo da requisição está ausente ou em formato inválido.",Map.of());}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<Map<String,Object>> conflito(DataIntegrityViolationException ex){return resposta(HttpStatus.CONFLICT,"A operação viola uma regra de integridade dos dados.",Map.of());}
 @ExceptionHandler(Exception.class) public ResponseEntity<Map<String,Object>> inesperado(Exception ex){return resposta(HttpStatus.INTERNAL_SERVER_ERROR,"Ocorreu um erro interno. Tente novamente mais tarde.",Map.of());}
 private ResponseEntity<Map<String,Object>> resposta(HttpStatus s,String mensagem,Map<String,Object> extra){Map<String,Object>b=new LinkedHashMap<>();b.put("timestamp",Instant.now().toString());b.put("status",s.value());b.put("erro",s.getReasonPhrase());b.put("mensagem",mensagem);b.putAll(extra);return ResponseEntity.status(s).body(b);}
}