package com.luis.course.claude.springboot.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductDto(
        UUID id,

        @NotBlank(message = "no puede estar vacío")
        @Size(min = 4, max = 40, message = "debe tener entre {min} y {max} caracteres")
        String name,

        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "2", inclusive = false, message = "debe ser mayor que {value}")
        @Digits(integer = 10, fraction = 6, message = "debe tener como máximo {integer} dígitos enteros y {fraction} decimales")
        BigDecimal price,

        @NotNull(message = "es obligatorio")
        @Min(value = 2, message = "debe ser mayor que 1")
        Integer quantity) {

    @Override
    public String toString() {
        return JsonMapper.shared().writeValueAsString(this);
    }
}
