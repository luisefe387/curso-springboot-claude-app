package com.luis.course.claude.springboot.controller;

import com.luis.course.claude.springboot.model.HeadersDto;
import com.luis.course.claude.springboot.model.MessageDto;
import com.luis.course.claude.springboot.model.ProductDto;
import com.luis.course.claude.springboot.model.ProductResponseDto;
import com.luis.course.claude.springboot.model.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.bind.Name;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Hello", description = "Endpoint de ejemplo para probar Swagger UI")
public class IndexController {

    private static final Logger log = LoggerFactory.getLogger(IndexController.class);

    private static final List<String> COLORS = List.of("red", "green", "blue", "yellow", "orange", "purple", "pink", "black");

    // Token público de ejemplo de jwt.io: no es una credencial real.
    private static final String SAMPLE_JWT = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9"
            + ".eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ"
            + ".SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";

    @GetMapping("/greeting")
    @Operation(summary = "Saludo", description = "Devuelve un saludo personalizado en formato JSON")
    public ResponseEntity<Map<String, Object>> hello(@RequestParam(defaultValue = "Mundo") String name) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Hola, " + name + "! Como estas?");
        response.put("name", name);
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    @GetMapping(value = "/greeting/user", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Saludo a un usuario", description = "Devuelve un saludo con el nombre, el apellido y el email del usuario")
    public Map<String, Object> helloUser(
            @RequestParam(defaultValue = "Juan") String name,
            @RequestParam(defaultValue = "Pérez") String lastname,
            @RequestParam(defaultValue = "juan.perez@example.com") String email) {
        Map<String, Object> user = new LinkedHashMap<>();
        user.put("name", name);
        user.put("lastname", lastname);
        user.put("email", email);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Hola, " + name + " " + lastname + "! Como estas?");
        response.put("user", user);
        response.put("timestamp", LocalDateTime.now());
        return response;
    }

    @GetMapping(value = "/greeting/user-dto", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Saludo a un usuario con DTO", description = "Devuelve un MessageDto con el saludo y los datos del usuario en un UserDto")
    public MessageDto helloUserDto(
            @RequestParam(defaultValue = "Luis") String name,
            @RequestParam(defaultValue = "Pedroza") String lastname,
            @RequestParam(defaultValue = "luis.pedroza@example.com") String email) {
        UserDto user = new UserDto(name, lastname, email);
        String message = "Hola, " + user.name() + " " + user.lastname() + "! Como estas?";
        return new MessageDto(message, user, LocalDateTime.now());
    }

    @GetMapping(value = "/greeting/user-response-entity")
    @Operation(summary = "Saludo a un usuario con ResponseEntity", description = "Devuelve un MessageDto con el saludo y los datos del usuario, envuelto en un ResponseEntity")
    public ResponseEntity<MessageDto> helloUserResponseEntity(
            @RequestParam(defaultValue = "Luis") String name,
            @RequestParam(defaultValue = "Pedroza") String lastname,
            @RequestParam(defaultValue = "luis.pedroza@example.com") String email,
            @RequestHeader(value = "X-Username", required = true, defaultValue = "Anonymous") String username,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = true) String authorization) {
        // El valor de Authorization es una credencial: solo se registra si llegó.
        log.info("Cabeceras recibidas: X-Username={}, Authorization presente={}", username, authorization != null);

        UserDto user = new UserDto(name, lastname, email);
        String message = "Hola, " + user.name() + " " + user.lastname() + "! Como estas?";
        HeadersDto headers = new HeadersDto(username, authorization);
        MessageDto body = new MessageDto(message, user, headers, LocalDateTime.now());
        String color = COLORS.get(ThreadLocalRandom.current().nextInt(COLORS.size()));
        return ResponseEntity.status(HttpStatus.OK)
        // .header("Content-Type", "application/json;charset=UTF-8")
        .header("X-Color", color)
        .header("X-Token", "Bearer " + SAMPLE_JWT)
        .body(body);
    }

    @GetMapping("/greeting/param")
    @Operation(summary = "Saludo con parámetro", description = "Saluda por el nombre recibido en el query string (de 4 a 14 caracteres) y devuelve también limit (de 5 a 50), page (desde 0) y la fecha y hora actuales. Los tres parámetros son obligatorios")
    public Map<String, Object> helloParam(
            @RequestParam
            @NotBlank(message = "no puede estar vacío")
            @Size(min = 4, max = 14, message = "debe tener entre 4 y 14 caracteres") String name,
            @RequestParam
            @Min(value = 5, message = "debe ser como mínimo 5")
            @Max(value = 50, message = "debe ser como máximo 50") Integer limit,
            @RequestParam
            @Min(value = 0, message = "debe ser como mínimo 0") Integer page) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Hola, " + name + "! Como estas?");
        response.put("name", name);
        response.put("limit", limit);
        response.put("page", page);
        response.put("date", LocalDateTime.now());
        return response;
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "Producto por ID", description = "Devuelve el ID de producto recibido en la ruta (de 1 a 45)")
    public Map<String, Object> findById(
            @PathVariable
            @Min(value = 1, message = "debe ser como mínimo 1")
            @Max(value = 45, message = "debe ser como máximo 45") Long id) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("productId", id);
        return response;
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Producto por código", description = "Devuelve el código de producto recibido en la ruta (de 3 a 10 caracteres)")
    public Map<String, Object> findByCode(
            @PathVariable
            @Size(min = 3, max = 10, message = "debe tener entre 3 y 10 caracteres") String code) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("code", code);
        return response;
    }

    @GetMapping("/hello/{name}/{age}")
    @Operation(summary = "Saludo con nombre y edad", description = "Saluda con el nombre (de 3 a 18 caracteres) y la edad (de 0 a 110) recibidos en la ruta")
    public Map<String, Object> helloPath(
            @PathVariable
            @NotBlank(message = "no puede estar vacío")
            @Size(min = 3, max = 18, message = "debe tener entre 3 y 18 caracteres") String name,
            @PathVariable
            @Min(value = 0, message = "debe ser como mínimo 0")
            @Max(value = 110, message = "debe ser como máximo 110") Integer age) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Hola, " + name + "! Tienes " + age + " años.");
        response.put("name", name);
        response.put("age", age);
        return response;
    }

    @PostMapping("/products")
    @Operation(summary = "Crear producto", description = "Recibe un producto en el cuerpo de la petición y lo devuelve con un mensaje y un ID único generado por el servidor; todavía no se guarda")
    @ApiResponse(responseCode = "201", description = "Producto recibido")
    public ResponseEntity<ProductResponseDto> createProduct(@Valid @RequestBody ProductDto product) {
        ProductDto newProduct = new ProductDto(UUID.randomUUID(), product.name(), product.price(), product.quantity());
        log.info("Producto recibido: {}", newProduct);
        ProductResponseDto body = new ProductResponseDto("Producto recibido", newProduct);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/users")
    @Operation(summary = "Crear usuario", description = "Recibe un usuario en el cuerpo de la petición y lo devuelve; todavía no se guarda")
    @ApiResponse(responseCode = "201", description = "Usuario recibido")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
}
