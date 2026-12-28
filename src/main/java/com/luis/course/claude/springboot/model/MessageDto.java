package com.luis.course.claude.springboot.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;

public record MessageDto(
        String message,
        UserDto user,
        @JsonInclude(JsonInclude.Include.NON_NULL) HeadersDto headers,
        LocalDateTime timestamp) {

    /** Mensaje sin cabeceras: el campo headers no aparece en la respuesta. */
    public MessageDto(String message, UserDto user, LocalDateTime timestamp) {
        this(message, user, null, timestamp);
    }

    @Override
    public String toString() {
        return JsonMapper.shared().writeValueAsString(this);
    }
}
