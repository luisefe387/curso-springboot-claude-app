package com.luis.course.claude.springboot.exception;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Convierte los errores de los parámetros, las cabeceras y el cuerpo en un 400 con el nombre de cada uno y su mensaje, sin detalles de la excepción.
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
        return Map.of(ex.getName(), typeMessage(ex.getRequiredType()));
    }

    /** Campos del cuerpo que no cumplen sus anotaciones de validación. */
    @ExceptionHandler
    public Map<String, String> handleInvalidBody(MethodArgumentNotValidException ex) {
        // TreeMap y sorted: el validador no garantiza el orden de los campos ni el de sus mensajes.
        return ex.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getDefaultMessage))
                .collect(Collectors.groupingBy(FieldError::getField, TreeMap::new,
                        Collectors.mapping(FieldError::getDefaultMessage, Collectors.joining("; "))));
    }

    /** Cuerpo ausente o mal formado, o con un campo de otro tipo, como price="abc". */
    @ExceptionHandler
    public Map<String, String> handleUnreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof MismatchedInputException cause) {
            String field = cause.getPath().stream()
                    .map(JacksonException.Reference::getPropertyName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));
            if (!field.isEmpty()) {
                return Map.of(field, typeMessage(cause.getTargetType()));
            }
        }
        return Map.of("body", "falta o no tiene un formato válido");
    }

    private static String typeMessage(Class<?> type) {
        if (type == Integer.class || type == Long.class) {
            return "debe ser un número entero";
        }
        return type == BigDecimal.class ? "debe ser un número" : "tiene un valor no válido";
    }
}
