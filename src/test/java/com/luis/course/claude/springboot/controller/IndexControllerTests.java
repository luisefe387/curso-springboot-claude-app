package com.luis.course.claude.springboot.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.oneOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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

    @ParameterizedTest(name = "format={0}")
    @ValueSource(strings = {"json", "xml"})
    @DisplayName("Incluye las cabeceras X-Color y X-Token en ambos formatos")
    void includesCustomHeaders(String format) throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL).param("format", format))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Color",
                        is(oneOf("red", "green", "blue", "yellow", "orange", "purple", "pink", "black"))))
                .andExpect(header().string("X-Token",
                        matchesPattern("Bearer [\\w-]+\\.[\\w-]+\\.[\\w-]+")));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("format=json responde en JSON, aunque Accept pida XML")
    void returnsJsonWhenFormatIsJson(String url) throws Exception {
        expectJson(mockMvc.perform(get(url).param("format", "json").accept(MediaType.APPLICATION_XML)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("format=xml responde en XML, aunque Accept pida JSON")
    void returnsXmlWhenFormatIsXml(String url) throws Exception {
        expectXml(mockMvc.perform(get(url).param("format", "xml").accept(MediaType.APPLICATION_JSON)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Sin format, Accept: application/json responde en JSON")
    void returnsJsonWhenAcceptIsJson(String url) throws Exception {
        expectJson(mockMvc.perform(get(url).accept(MediaType.APPLICATION_JSON)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Sin format, Accept: application/xml responde en XML")
    void returnsXmlWhenAcceptIsXml(String url) throws Exception {
        expectXml(mockMvc.perform(get(url).accept(MediaType.APPLICATION_XML)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Sin format ni Accept responde en JSON")
    void returnsJsonByDefault(String url) throws Exception {
        expectJson(mockMvc.perform(get(url)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Responde 406 con un formato desconocido")
    void rejectsUnknownFormat(String url) throws Exception {
        mockMvc.perform(get(url).param("format", "pdf"))
                .andExpect(status().isNotAcceptable());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Incluye los datos del usuario en JSON")
    void includesUserDataInJson(String url) throws Exception {
        expectJson(mockMvc.perform(getAnaGomez(url).param("format", "json")))
                .andExpect(jsonPath("$.message").value("Hola, Ana Gómez! Como estas?"))
                .andExpect(jsonPath("$.user.name").value("Ana"))
                .andExpect(jsonPath("$.user.lastname").value("Gómez"))
                .andExpect(jsonPath("$.user.email").value("ana.gomez@example.com"));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Incluye los datos del usuario en XML")
    void includesUserDataInXml(String url) throws Exception {
        expectXml(mockMvc.perform(getAnaGomez(url).param("format", "xml")))
                .andExpect(xpath("/*/message").string("Hola, Ana Gómez! Como estas?"))
                .andExpect(xpath("/*/user/name").string("Ana"))
                .andExpect(xpath("/*/user/lastname").string("Gómez"))
                .andExpect(xpath("/*/user/email").string("ana.gomez@example.com"));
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

    private static MockHttpServletRequestBuilder getAnaGomez(String url) {
        return get(url)
                .param("name", "Ana")
                .param("lastname", "Gómez")
                .param("email", "ana.gomez@example.com");
    }

    private static ResultActions expectJson(ResultActions result) throws Exception {
        return result
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    private static ResultActions expectXml(ResultActions result) throws Exception {
        return result
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/*/message[text()]").exists())
                .andExpect(xpath("/*/timestamp[text()]").exists());
    }
}
