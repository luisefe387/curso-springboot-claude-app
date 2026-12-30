package com.luis.course.claude.springboot.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Número del RUT colombiano (NIT) con su dígito de verificación, como 900123456-8.
 * Un valor nulo o vacío se considera válido: para exigirlo, combínala con {@code @NotBlank}.
 */
@Documented
@Constraint(validatedBy = RutValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Rut {

    String message() default "debe ser un RUT colombiano válido, como 900123456-8";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
