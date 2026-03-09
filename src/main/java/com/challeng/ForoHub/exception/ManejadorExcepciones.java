package com.challeng.ForoHub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ManejadorExcepciones {

    @ExceptionHandler(TopicoYaExisteException.class)
    public ResponseEntity<Map<String, Object>> manejarTopicoYaExiste(TopicoYaExisteException ex) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("message", "Ya existe un tópico con el mismo título y mensaje");
        respuesta.put("error", "Conflicto - Tópico Duplicado");
        respuesta.put("status", 409);
        respuesta.put("timestamp", LocalDateTime.now());
        respuesta.put("path", "/topicos");
        
        System.err.println("⚠️ ERROR 409: Ya existe un tópico con el mismo título y mensaje");
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, Object> respuesta = new HashMap<>();
        Map<String, String> erroresCampos = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String nombreCampo = ((FieldError) error).getField();
            String mensaje = error.getDefaultMessage();
            erroresCampos.put(nombreCampo, mensaje);
        });

        respuesta.put("timestamp", LocalDateTime.now());
        respuesta.put("status", HttpStatus.BAD_REQUEST.value());
        respuesta.put("error", "Validación fallida");
        respuesta.put("message", "Existen campos inválidos o vacíos");
        respuesta.put("errores", erroresCampos);
        respuesta.put("path", "/topicos");
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> manejarRecursoNoEncontrado(RecursoNoEncontradoException ex) {
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("message", ex.getMessage());
        respuesta.put("error", "Recurso no encontrado");
        respuesta.put("status", 404);
        respuesta.put("timestamp", LocalDateTime.now());
        respuesta.put("path", "/topicos");
        
        System.out.println("ℹ️ ERROR 404: " + ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
    }
}
