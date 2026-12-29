package com.luis.course.claude.springboot.model;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductDto(
        UUID id,

        @NotBlank(message = "no puede estar vacío")
        @Size(max = 100, message = "debe tener como máximo {max} caracteres")
        String name,

        @NotNull(message = "es obligatorio")
        @Positive(message = "debe ser mayor que 0")
        @Digits(integer = 10, fraction = 6, message = "debe tener como máximo {integer} dígitos enteros y {fraction} decimales")
        BigDecimal price,

        @NotNull(message = "es obligatorio")
        @Min(value = 0, message = "debe ser como mínimo {value}")
        Integer quantity) {

    @Override
    public String toString() {
        return JsonMapper.shared().writeValueAsString(this);
    }
}
