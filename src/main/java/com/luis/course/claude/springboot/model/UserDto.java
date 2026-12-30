package com.luis.course.claude.springboot.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.json.JsonMapper;

public record UserDto(
        @NotBlank(message = "no puede estar vacío")
        @Size(min = 3, max = 20, message = "debe tener entre {min} y {max} caracteres")
        String name,

        @NotBlank(message = "no puede estar vacío")
        @Size(min = 3, max = 20, message = "debe tener entre {min} y {max} caracteres")
        String lastname,

        @NotBlank(message = "no puede estar vacío")
        @Email(message = "debe ser un email válido")
        String email,

        @NotNull(message = "es obligatorio")
        @Min(value = 0, message = "debe ser como mínimo {value}")
        @Max(value = 110, message = "debe ser como máximo {value}")
        @JsonInclude(JsonInclude.Include.NON_NULL)
        Integer age) {

    /** Usuario sin edad: el campo age no aparece en la respuesta. */
    public UserDto(String name, String lastname, String email) {
        this(name, lastname, email, null);
    }

    @Override
    public String toString() {
        return JsonMapper.shared().writeValueAsString(this);
    }
}
