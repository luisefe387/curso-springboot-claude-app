package com.luis.course.claude.springboot.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class RutValidatorTests {

    private final RutValidator validator = new RutValidator();

    // Los dos primeros son NIT públicos: Bancolombia y Ecopetrol.
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"890903938-8", "899999068-1", "900123456-8", "100007-0", "100004-9", "1234567890-2"})
    @DisplayName("Acepta un RUT con el dígito de verificación correcto")
    void acceptsValidRut(String rut) {
        assertThat(validator.isValid(rut, null)).isTrue();
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"890903938-7", "890903983-8", "900123456-0"})
    @DisplayName("Rechaza un RUT con el dígito de verificación incorrecto")
    void rejectsWrongCheckDigit(String rut) {
        assertThat(validator.isValid(rut, null)).isFalse();
    }

    @ParameterizedTest(name = "[{0}]")
    @ValueSource(strings = {"9001234568", "900.123.456-8", "900123456-", "900123456-88", "12345-1", "12345678901-1", "90012345A-8", " 900123456-8"})
    @DisplayName("Rechaza un RUT con otro formato")
    void rejectsWrongFormat(String rut) {
        assertThat(validator.isValid(rut, null)).isFalse();
    }

    @ParameterizedTest(name = "[{0}]")
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("Deja los valores vacíos a @NotBlank")
    void ignoresBlankValues(String rut) {
        assertThat(validator.isValid(rut, null)).isTrue();
    }
}
