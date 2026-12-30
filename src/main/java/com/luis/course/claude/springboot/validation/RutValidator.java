package com.luis.course.claude.springboot.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class RutValidator implements ConstraintValidator<Rut, String> {

    /** De 6 a 10 dígitos, un guion y el dígito de verificación. */
    private static final Pattern FORMAT = Pattern.compile("[0-9]{6,10}-[0-9]");

    /** Pesos de la DIAN, del dígito de la derecha al de la izquierda. */
    private static final int[] WEIGHTS = {3, 7, 13, 17, 19, 23, 29, 37, 41, 43};

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        if (!FORMAT.matcher(value).matches()) {
            return false;
        }
        String[] parts = value.split("-");
        return checkDigit(parts[0]) == Integer.parseInt(parts[1]);
    }

    private static int checkDigit(String number) {
        int sum = 0;
        for (int i = 0; i < number.length(); i++) {
            int digit = number.charAt(number.length() - 1 - i) - '0';
            sum += digit * WEIGHTS[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? remainder : 11 - remainder;
    }
}
