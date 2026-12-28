package com.luis.course.claude.springboot.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserDtoTests {

    @Test
    @DisplayName("toString devuelve el usuario en JSON")
    void toStringReturnsJson() {
        UserDto user = new UserDto("Luis", "Pedroza", "luis.pedroza@example.com");

        assertThat(user).hasToString("""
                {"name":"Luis","lastname":"Pedroza","email":"luis.pedroza@example.com"}""");
    }

    @Test
    @DisplayName("toString produce JSON válido con comillas y valores nulos")
    void toStringEscapesQuotesAndSupportsNulls() {
        UserDto user = new UserDto("Luis \"Lucho\"", "Pedroza", null);

        assertThat(user).hasToString("{\"name\":\"Luis \\\"Lucho\\\"\",\"lastname\":\"Pedroza\",\"email\":null}");
    }
}
