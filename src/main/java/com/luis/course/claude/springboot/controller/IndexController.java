package com.luis.course.claude.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Hello", description = "Endpoint de ejemplo para probar Swagger UI")
public class IndexController {

    @GetMapping("/greeting")
    @Operation(summary = "Saludo", description = "Devuelve un saludo personalizado en formato JSON")
    public ResponseEntity<Map<String, Object>> hello(@RequestParam(defaultValue = "Mundo") String name) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Hola, " + name + "! Como estas?");
        response.put("name", name);
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }
}
