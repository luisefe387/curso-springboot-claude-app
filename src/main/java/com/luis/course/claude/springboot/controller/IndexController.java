package com.luis.course.claude.springboot.controller;

import com.luis.course.claude.springboot.model.MessageDto;
import com.luis.course.claude.springboot.model.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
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
            @RequestParam(defaultValue = "luis.pedroza@example.com") String email) {
        UserDto user = new UserDto(name, lastname, email);
        String message = "Hola, " + user.name() + " " + user.lastname() + "! Como estas?";
        MessageDto body = new MessageDto(message, user, LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.OK)
        // .header("Content-Type", "application/json;charset=UTF-8")
        .body(body);
    }
}
