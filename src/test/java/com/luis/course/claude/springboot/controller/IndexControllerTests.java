package com.luis.course.claude.springboot.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

/**
 * Pruebas de integración con el contexto completo de Spring y el servidor HTTP simulado por MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
class IndexControllerTests {

    private static final String GREETING_URL = "/api/v1/greeting";
    private static final String GREETING_USER_URL = "/api/v1/greeting/user";
    private static final String GREETING_USER_DTO_URL = "/api/v1/greeting/user-dto";
    private static final String GREETING_USER_RESPONSE_ENTITY_URL = "/api/v1/greeting/user-response-entity";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Saluda con el nombre recibido y responde en JSON")
    void greetsWithGivenName() throws Exception {
        mockMvc.perform(get(GREETING_URL).param("name", "Luis"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Hola, Luis! Como estas?"))
                .andExpect(jsonPath("$.name").value("Luis"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("Usa 'Mundo' cuando no se envía el nombre")
    void usesDefaultNameWhenMissing() throws Exception {
        mockMvc.perform(get(GREETING_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hola, Mundo! Como estas?"))
                .andExpect(jsonPath("$.name").value("Mundo"));
    }

    @Test
    @DisplayName("Usa 'Mundo' cuando el nombre llega vacío")
    void usesDefaultNameWhenEmpty() throws Exception {
        mockMvc.perform(get(GREETING_URL).param("name", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mundo"));
    }

    @Test
    @DisplayName("Saluda al usuario con su nombre, apellido y email")
    void greetsUserWithGivenData() throws Exception {
        mockMvc.perform(get(GREETING_USER_URL)
                        .param("name", "Ana")
                        .param("lastname", "Gómez")
                        .param("email", "ana.gomez@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Hola, Ana Gómez! Como estas?"))
                .andExpect(jsonPath("$.user.name").value("Ana"))
                .andExpect(jsonPath("$.user.lastname").value("Gómez"))
                .andExpect(jsonPath("$.user.email").value("ana.gomez@example.com"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("Usa los datos de ejemplo cuando no se envía el usuario")
    void usesDefaultUserWhenMissing() throws Exception {
        mockMvc.perform(get(GREETING_USER_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hola, Juan Pérez! Como estas?"))
                .andExpect(jsonPath("$.user.name").value("Juan"))
                .andExpect(jsonPath("$.user.lastname").value("Pérez"))
                .andExpect(jsonPath("$.user.email").value("juan.perez@example.com"));
    }

    @Test
    @DisplayName("Devuelve los campos de la respuesta y del usuario en el orden esperado")
    void returnsUserFieldsInOrder() throws Exception {
        mockMvc.perform(get(GREETING_USER_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys()", contains("message", "user", "timestamp")))
                .andExpect(jsonPath("$.user.keys()", contains("name", "lastname", "email")));
    }

    @Test
    @DisplayName("Saluda al usuario del DTO con su nombre, apellido y email")
    void greetsUserDtoWithGivenData() throws Exception {
        mockMvc.perform(get(GREETING_USER_DTO_URL)
                        .param("name", "Ana")
                        .param("lastname", "Gómez")
                        .param("email", "ana.gomez@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Hola, Ana Gómez! Como estas?"))
                .andExpect(jsonPath("$.user.name").value("Ana"))
                .andExpect(jsonPath("$.user.lastname").value("Gómez"))
                .andExpect(jsonPath("$.user.email").value("ana.gomez@example.com"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DisplayName("Usa los datos de ejemplo en el DTO cuando no se envía el usuario")
    void usesDefaultUserDtoWhenMissing() throws Exception {
        mockMvc.perform(get(GREETING_USER_DTO_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hola, Luis Pedroza! Como estas?"))
                .andExpect(jsonPath("$.user.name").value("Luis"))
                .andExpect(jsonPath("$.user.lastname").value("Pedroza"))
                .andExpect(jsonPath("$.user.email").value("luis.pedroza@example.com"));
    }

    @Test
    @DisplayName("Devuelve los campos de la respuesta y del DTO en el orden esperado")
    void returnsUserDtoFieldsInOrder() throws Exception {
        mockMvc.perform(get(GREETING_USER_DTO_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys()", contains("message", "user", "timestamp")))
                .andExpect(jsonPath("$.user.keys()", contains("name", "lastname", "email")));
    }

    @Test
    @DisplayName("Saluda en XML con ResponseEntity usando los datos recibidos")
    void greetsUserResponseEntityWithGivenData() throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL)
                        .param("format", "xml")
                        .param("name", "Ana")
                        .param("lastname", "Gómez")
                        .param("email", "ana.gomez@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/MessageDto/message").string("Hola, Ana Gómez! Como estas?"))
                .andExpect(xpath("/MessageDto/user/name").string("Ana"))
                .andExpect(xpath("/MessageDto/user/lastname").string("Gómez"))
                .andExpect(xpath("/MessageDto/user/email").string("ana.gomez@example.com"))
                .andExpect(xpath("/MessageDto/timestamp[text()]").exists());
    }

    @Test
    @DisplayName("Usa los datos de ejemplo en XML cuando no se envía el usuario")
    void usesDefaultUserResponseEntityWhenMissing() throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL).param("format", "xml"))
                .andExpect(status().isOk())
                .andExpect(xpath("/MessageDto/message").string("Hola, Luis Pedroza! Como estas?"))
                .andExpect(xpath("/MessageDto/user/name").string("Luis"))
                .andExpect(xpath("/MessageDto/user/lastname").string("Pedroza"))
                .andExpect(xpath("/MessageDto/user/email").string("luis.pedroza@example.com"));
    }

    @Test
    @DisplayName("Devuelve los campos del XML en el orden esperado")
    void returnsUserResponseEntityFieldsInOrder() throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL).param("format", "xml"))
                .andExpect(status().isOk())
                .andExpect(xpath("/MessageDto/message/following-sibling::user/following-sibling::timestamp").exists())
                .andExpect(xpath("/MessageDto/user/name/following-sibling::lastname/following-sibling::email").exists());
    }

    @Test
    @DisplayName("Responde en JSON con format=json, aunque la cabecera Accept pida XML")
    void formatParameterTakesPrecedenceOverAcceptHeader() throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL)
                        .param("format", "json")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Hola, Luis Pedroza! Como estas?"))
                .andExpect(jsonPath("$.user.name").value("Luis"));
    }

    @Test
    @DisplayName("Usa la cabecera Accept cuando no se envía format")
    void usesAcceptHeaderWhenFormatIsMissing() throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));
    }

    @Test
    @DisplayName("Responde en JSON cuando no se indica ningún formato")
    void returnsJsonByDefault() throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Responde 406 si el endpoint solo produce JSON y se pide XML")
    void rejectsXmlWhenEndpointOnlyProducesJson() throws Exception {
        mockMvc.perform(get(GREETING_USER_DTO_URL).param("format", "xml"))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    @DisplayName("Rechaza los métodos HTTP no permitidos")
    void rejectsUnsupportedMethod() throws Exception {
        mockMvc.perform(post(GREETING_URL))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    @DisplayName("Responde 404 en una ruta que no existe")
    void returnsNotFoundForUnknownPath() throws Exception {
        mockMvc.perform(get("/api/v1/no-existe"))
                .andExpect(status().isNotFound());
    }
}
