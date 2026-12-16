package com.luis.course.claude.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/hello")
@Tag(name = "Hello", description = "Endpoint de ejemplo para probar Swagger UI")
public class HelloController {

    @GetMapping
    @Operation(summary = "Saludo", description = "Devuelve un saludo personalizado")
    public Map<String, String> hello(@RequestParam(defaultValue = "Mundo") String name) {
        return Map.of("message", "Hola, " + name + "!");
    }
}
