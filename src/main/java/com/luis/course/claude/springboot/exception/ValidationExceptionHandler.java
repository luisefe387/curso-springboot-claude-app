package com.luis.course.claude.springboot.exception;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Convierte los errores de los parámetros en un 400 con el nombre de cada uno y su mensaje, sin detalles de la excepción.
 */
@RestControllerAdvice
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ValidationExceptionHandler {

    /** Parámetros que no cumplen sus anotaciones de validación. */
    @ExceptionHandler
    public Map<String, String> handleValidation(HandlerMethodValidationException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getParameterValidationResults().forEach(result -> errors.put(
                result.getMethodParameter().getParameterName(),
                // Orden fijo: el validador no garantiza el de los mensajes de un mismo parámetro.
                result.getResolvableErrors().stream()
                        .map(MessageSourceResolvable::getDefaultMessage)
                        .sorted()
                        .collect(Collectors.joining("; "))));
        return errors;
    }

    @ExceptionHandler
    public Map<String, String> handleMissingParameter(MissingServletRequestParameterException ex) {
        return Map.of(ex.getParameterName(), "es obligatorio");
    }

    @ExceptionHandler
    public Map<String, String> handleMissingHeader(MissingRequestHeaderException ex) {
        return Map.of(ex.getHeaderName(), "es obligatorio");
    }

    /** Parámetros que no se pueden convertir a su tipo, como limit=abc. */
    @ExceptionHandler
    public Map<String, String> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = ex.getRequiredType() == Integer.class || ex.getRequiredType() == Long.class
                ? "debe ser un número entero"
                : "tiene un valor no válido";
        return Map.of(ex.getName(), message);
    }
}
