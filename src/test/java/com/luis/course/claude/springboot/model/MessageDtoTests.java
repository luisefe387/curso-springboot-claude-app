package com.luis.course.claude.springboot.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class MessageDtoTests {

    @Test
    @DisplayName("toString devuelve el mensaje en JSON con el usuario anidado")
    void toStringReturnsJsonWithNestedUser() {
        UserDto user = new UserDto("Luis", "Pedroza", "luis.pedroza@example.com");
        MessageDto message = new MessageDto("Hola, Luis Pedroza!", user, LocalDateTime.of(2026, 12, 28, 10, 30, 15));

        assertThat(message).hasToString("""
                {"message":"Hola, Luis Pedroza!",\
                "user":{"name":"Luis","lastname":"Pedroza","email":"luis.pedroza@example.com"},\
                "timestamp":"2026-12-28T10:30:15"}""");
    }
}
