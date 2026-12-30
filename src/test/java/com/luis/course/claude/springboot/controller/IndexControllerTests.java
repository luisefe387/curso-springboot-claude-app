package com.luis.course.claude.springboot.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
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
@ExtendWith(OutputCaptureExtension.class)
class IndexControllerTests {

    private static final String GREETING_URL = "/api/v1/greeting";
    private static final String GREETING_PARAM_URL = "/api/v1/greeting/param";
    private static final String USERS_URL = "/api/v1/users";
    private static final String PRODUCTS_URL = "/api/v1/products";
    private static final String PRODUCT_URL = "/api/v1/products/{id}";
    private static final String PRODUCT_CODE_URL = "/api/v1/code/{code}";
    private static final String HELLO_URL = "/api/v1/hello/{name}/{age}";
    private static final String GREETING_USER_URL = "/api/v1/greeting/user";
    private static final String GREETING_USER_DTO_URL = "/api/v1/greeting/user-dto";
    private static final String GREETING_USER_RESPONSE_ENTITY_URL = "/api/v1/greeting/user-response-entity";

    private static final String UUID_PATTERN = "[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}";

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
        mockMvc.perform(getAuthorized(GREETING_USER_RESPONSE_ENTITY_URL)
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
        mockMvc.perform(getAuthorized(GREETING_USER_RESPONSE_ENTITY_URL).param("format", "xml"))
                .andExpect(status().isOk())
                .andExpect(xpath("/MessageDto/message").string("Hola, Luis Pedroza! Como estas?"))
                .andExpect(xpath("/MessageDto/user/name").string("Luis"))
                .andExpect(xpath("/MessageDto/user/lastname").string("Pedroza"))
                .andExpect(xpath("/MessageDto/user/email").string("luis.pedroza@example.com"));
    }

    @Test
    @DisplayName("Devuelve los campos del XML en el orden esperado")
    void returnsUserResponseEntityFieldsInOrder() throws Exception {
        mockMvc.perform(getAuthorized(GREETING_USER_RESPONSE_ENTITY_URL).param("format", "xml"))
                .andExpect(status().isOk())
                .andExpect(xpath("/MessageDto/message/following-sibling::user/following-sibling::timestamp").exists())
                .andExpect(xpath("/MessageDto/user/name/following-sibling::lastname/following-sibling::email").exists());
    }

    @Test
    @DisplayName("Devuelve X-Username y Authorization en JSON sin registrar el token")
    void receivesRequestHeaders(CapturedOutput output) throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL)
                        .header("X-Username", "luis")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headers.username").value("luis"))
                .andExpect(jsonPath("$.headers.authorization").value("Bearer token-de-prueba"));

        assertThat(output)
                .contains("X-Username=luis, Authorization presente=true")
                .doesNotContain("token-de-prueba");
    }

    @Test
    @DisplayName("Usa 'Anonymous' cuando no llega X-Username")
    void usesDefaultUsernameWhenMissing() throws Exception {
        mockMvc.perform(getAuthorized(GREETING_USER_RESPONSE_ENTITY_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headers.username").value("Anonymous"));
    }

    @Test
    @DisplayName("Responde 400 cuando falta Authorization")
    void rejectsMissingAuthorization() throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL).header("X-Username", "luis"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"Authorization\": \"es obligatorio\"}", JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Devuelve las cabeceras de la petición en XML")
    void returnsRequestHeadersInXml() throws Exception {
        mockMvc.perform(get(GREETING_USER_RESPONSE_ENTITY_URL)
                        .param("format", "xml")
                        .header("X-Username", "luis")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba"))
                .andExpect(status().isOk())
                .andExpect(xpath("/MessageDto/headers/username").string("luis"))
                .andExpect(xpath("/MessageDto/headers/authorization").string("Bearer token-de-prueba"));
    }

    @Test
    @DisplayName("El saludo con DTO no incluye el campo headers")
    void userDtoOmitsHeaders() throws Exception {
        mockMvc.perform(get(GREETING_USER_DTO_URL).header("X-Username", "luis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(not(hasKey("headers"))));
    }

    @ParameterizedTest(name = "format={0}")
    @ValueSource(strings = {"json", "xml"})
    @DisplayName("Incluye las cabeceras X-Color y X-Token en ambos formatos")
    void includesCustomHeaders(String format) throws Exception {
        mockMvc.perform(getAuthorized(GREETING_USER_RESPONSE_ENTITY_URL).param("format", format))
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
        expectJson(mockMvc.perform(getAuthorized(url).param("format", "json").accept(MediaType.APPLICATION_XML)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("format=xml responde en XML, aunque Accept pida JSON")
    void returnsXmlWhenFormatIsXml(String url) throws Exception {
        expectXml(mockMvc.perform(getAuthorized(url).param("format", "xml").accept(MediaType.APPLICATION_JSON)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Sin format, Accept: application/json responde en JSON")
    void returnsJsonWhenAcceptIsJson(String url) throws Exception {
        expectJson(mockMvc.perform(getAuthorized(url).accept(MediaType.APPLICATION_JSON)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Sin format, Accept: application/xml responde en XML")
    void returnsXmlWhenAcceptIsXml(String url) throws Exception {
        expectXml(mockMvc.perform(getAuthorized(url).accept(MediaType.APPLICATION_XML)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Sin format ni Accept responde en JSON")
    void returnsJsonByDefault(String url) throws Exception {
        expectJson(mockMvc.perform(getAuthorized(url)));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {GREETING_URL, GREETING_USER_URL, GREETING_USER_DTO_URL, GREETING_USER_RESPONSE_ENTITY_URL})
    @DisplayName("Responde 406 con un formato desconocido")
    void rejectsUnknownFormat(String url) throws Exception {
        mockMvc.perform(getAuthorized(url).param("format", "pdf"))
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
    @DisplayName("Saluda por el nombre recibido y devuelve limit, page y date")
    void greetsWithParam() throws Exception {
        mockMvc.perform(get(GREETING_PARAM_URL + "?name=Luis&limit=25&page=3"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Hola, Luis! Como estas?"))
                .andExpect(jsonPath("$.name").value("Luis"))
                .andExpect(jsonPath("$.limit").value(25))
                .andExpect(jsonPath("$.page").value(3))
                .andExpect(jsonPath("$.date").isNotEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"?name=Luis&limit=5&page=0", "?name=Luis&limit=50&page=0",
            "?name=Juan Sebastian&limit=10&page=0"})
    @DisplayName("Acepta los valores límite de name, limit y page")
    void acceptsBoundaryParams(String query) throws Exception {
        mockMvc.perform(get(GREETING_PARAM_URL + query))
                .andExpect(status().isOk());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "?name=Ana&limit=10&page=0", "?name=Juan Sebastiano&limit=10&page=0",
            "?limit=10&page=0", "?name=&limit=10&page=0", "?name=     &limit=10&page=0",
            "?name=Luis&page=0", "?name=Luis&limit=4&page=0", "?name=Luis&limit=51&page=0", "?name=Luis&limit=abc&page=0",
            "?name=Luis&limit=10", "?name=Luis&limit=10&page=-1", "?name=Luis&limit=10&page=abc"})
    @DisplayName("Responde 400 cuando name, limit o page faltan o no son válidos")
    void rejectsInvalidParams(String query) throws Exception {
        mockMvc.perform(get(GREETING_PARAM_URL + query))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            ?name=Ana&limit=10&page=0    | {"name": "debe tener entre 4 y 14 caracteres"}
            ?name=     &limit=10&page=0  | {"name": "no puede estar vacío"}
            ?name=&limit=10&page=0       | {"name": "debe tener entre 4 y 14 caracteres; no puede estar vacío"}
            ?name=Luis&limit=4&page=0    | {"limit": "debe ser como mínimo 5"}
            ?name=Luis&limit=51&page=0   | {"limit": "debe ser como máximo 50"}
            ?name=Luis&limit=10&page=-1  | {"page": "debe ser como mínimo 0"}
            ?name=Luis&limit=abc&page=0  | {"limit": "debe ser un número entero"}
            ?limit=10&page=0             | {"name": "es obligatorio"}
            ?name=Ana&limit=4&page=-1    | {"name": "debe tener entre 4 y 14 caracteres", "limit": "debe ser como mínimo 5", "page": "debe ser como mínimo 0"}
            """)
    @DisplayName("El error 400 solo contiene cada parámetro con su mensaje")
    void returnsOnlyParameterMessages(String query, String expectedBody) throws Exception {
        mockMvc.perform(get(GREETING_PARAM_URL + query))
                .andExpect(status().isBadRequest())
                .andExpect(content().json(expectedBody, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("El error 400 también se puede pedir en XML")
    void returnsParameterMessagesInXml() throws Exception {
        mockMvc.perform(get(GREETING_PARAM_URL + "?name=Luis&limit=4&page=0&format=xml"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/Map/limit").string("debe ser como mínimo 5"));
    }

    @Test
    @DisplayName("Devuelve en JSON el ID de producto recibido en la ruta")
    void findsProductById() throws Exception {
        mockMvc.perform(get(PRODUCT_URL, 15))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"productId\": 15}", JsonCompareMode.STRICT));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(longs = {1, 45})
    @DisplayName("Acepta los valores límite del ID de producto")
    void acceptsBoundaryProductIds(long id) throws Exception {
        mockMvc.perform(get(PRODUCT_URL, id))
                .andExpect(status().isOk());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"0, debe ser como mínimo 1", "46, debe ser como máximo 45"})
    @DisplayName("Responde 400 cuando el ID de producto no está entre 1 y 45")
    void rejectsProductIdOutOfRange(long id, String message) throws Exception {
        mockMvc.perform(get(PRODUCT_URL, id))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"id\": \"" + message + "\"}", JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Responde 400 cuando el ID de producto no es un número entero")
    void rejectsNonNumericProductId() throws Exception {
        mockMvc.perform(get(PRODUCT_URL, "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"id\": \"debe ser un número entero\"}", JsonCompareMode.STRICT));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"A12", "ABC1234567", "12345"})
    @DisplayName("Devuelve en JSON el código de producto de 3 a 10 caracteres como texto")
    void findsProductByCode(String code) throws Exception {
        mockMvc.perform(get(PRODUCT_CODE_URL, code))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"code\": \"" + code + "\"}", JsonCompareMode.STRICT));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"A1", "ABC12345678"})
    @DisplayName("Responde 400 cuando el código de producto no tiene entre 3 y 10 caracteres")
    void rejectsProductCodeWithInvalidLength(String code) throws Exception {
        mockMvc.perform(get(PRODUCT_CODE_URL, code))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"code\": \"debe tener entre 3 y 10 caracteres\"}", JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Saluda con el nombre y la edad recibidos en la ruta")
    void greetsWithPathVariables() throws Exception {
        mockMvc.perform(get(HELLO_URL, "José", 30))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {"message": "Hola, José! Tienes 30 años.", "name": "José", "age": 30}
                        """, JsonCompareMode.STRICT));
    }

    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource({"Ana, 0", "Maria Jose Ramirez, 110"})
    @DisplayName("Acepta los valores límite del nombre y la edad de la ruta")
    void acceptsBoundaryPathVariables(String name, int age) throws Exception {
        mockMvc.perform(get(HELLO_URL, name, age))
                .andExpect(status().isOk());
    }

    @ParameterizedTest(name = "[{0}], {1}")
    @CsvSource(delimiter = '|', textBlock = """
            Al                  | 30  | {"name": "debe tener entre 3 y 18 caracteres"}
            Maria Jose Gonzalez | 30  | {"name": "debe tener entre 3 y 18 caracteres"}
            '    '              | 30  | {"name": "no puede estar vacío"}
            Luis                | -1  | {"age": "debe ser como mínimo 0"}
            Luis                | 111 | {"age": "debe ser como máximo 110"}
            Al                  | 111 | {"name": "debe tener entre 3 y 18 caracteres", "age": "debe ser como máximo 110"}
            """)
    @DisplayName("Responde 400 cuando el nombre o la edad de la ruta no son válidos")
    void rejectsInvalidPathVariables(String name, int age, String expectedBody) throws Exception {
        mockMvc.perform(get(HELLO_URL, name, age))
                .andExpect(status().isBadRequest())
                .andExpect(content().json(expectedBody, JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Responde 400 cuando la edad de la ruta no es un número entero")
    void rejectsNonNumericAge() throws Exception {
        mockMvc.perform(get(HELLO_URL, "Luis", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("{\"age\": \"debe ser un número entero\"}", JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Recibe un producto en JSON y responde 201 con un mensaje y el producto completo")
    void createsProductFromJson() throws Exception {
        String product = """
                {"name": "Teclado", "price": 49.99, "quantity": 3}
                """;

        mockMvc.perform(post(PRODUCTS_URL).contentType(MediaType.APPLICATION_JSON).content(product))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Producto recibido"))
                .andExpect(jsonPath("$.product.keys()", contains("id", "name", "price", "quantity")))
                .andExpect(jsonPath("$.product.id").value(matchesPattern(UUID_PATTERN)))
                .andExpect(jsonPath("$.product.name").value("Teclado"))
                .andExpect(jsonPath("$.product.price").value(49.99))
                .andExpect(jsonPath("$.product.quantity").value(3));
    }

    @Test
    @DisplayName("Escribe en el log el producto recibido, en JSON y con su ID")
    void logsReceivedProductAsJson(CapturedOutput output) throws Exception {
        String id = createProductAndGetId("{\"name\": \"Teclado\", \"price\": 49.99, \"quantity\": 3}");

        assertThat(output).contains(
                "Producto recibido: {\"id\":\"" + id + "\",\"name\":\"Teclado\",\"price\":49.99,\"quantity\":3}");
    }

    @Test
    @DisplayName("Asigna un ID distinto a cada producto, aunque los datos sean iguales")
    void assignsUniqueProductIds() throws Exception {
        String product = "{\"name\": \"Teclado\", \"price\": 49.99, \"quantity\": 3}";

        assertThat(createProductAndGetId(product)).isNotEqualTo(createProductAndGetId(product));
    }

    @Test
    @DisplayName("Reemplaza el ID de producto que envía el cliente")
    void replacesProductIdFromClient() throws Exception {
        String clientId = "00000000-0000-0000-0000-000000000001";
        String product = "{\"id\": \"" + clientId + "\", \"name\": \"Teclado\", \"price\": 49.99, \"quantity\": 3}";

        assertThat(createProductAndGetId(product)).matches(UUID_PATTERN).isNotEqualTo(clientId);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "{\"name\": \"Mesa\", \"price\": 2.000001, \"quantity\": 2}",
            "{\"name\": \"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\", \"price\": 9999999999.999999, \"quantity\": 2}"})
    @DisplayName("Acepta los valores límite del producto")
    void acceptsBoundaryProduct(String product) throws Exception {
        mockMvc.perform(post(PRODUCTS_URL).contentType(MediaType.APPLICATION_JSON).content(product))
                .andExpect(status().isCreated());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            {"name": "     ", "price": 3, "quantity": 2}             | {"name": "no puede estar vacío"}
            {"price": 3, "quantity": 2}                              | {"name": "no puede estar vacío"}
            {"name": "Sol", "price": 3, "quantity": 2}               | {"name": "debe tener entre 4 y 40 caracteres"}
            {"name": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "price": 3, "quantity": 2}     | {"name": "debe tener entre 4 y 40 caracteres"}
            {"name": "Teclado", "quantity": 2}                       | {"price": "es obligatorio"}
            {"name": "Teclado", "price": 2, "quantity": 2}           | {"price": "debe ser mayor que 2"}
            {"name": "Teclado", "price": 3.1234567, "quantity": 2}   | {"price": "debe tener como máximo 10 dígitos enteros y 6 decimales"}
            {"name": "Teclado", "price": 12345678901, "quantity": 2} | {"price": "debe tener como máximo 10 dígitos enteros y 6 decimales"}
            {"name": "Teclado", "price": "abc", "quantity": 2}       | {"price": "debe ser un número"}
            {"name": "Teclado", "price": 3}                          | {"quantity": "es obligatorio"}
            {"name": "Teclado", "price": 3, "quantity": 1}           | {"quantity": "debe ser mayor que 1"}
            {"name": "Teclado", "price": 3, "quantity": 3.5}         | {"quantity": "debe ser un número entero"}
            {"name": "Teclado", "price": 3, "quantity": "abc"}       | {"quantity": "debe ser un número entero"}
            {}                                                       | {"name": "no puede estar vacío", "price": "es obligatorio", "quantity": "es obligatorio"}
            {"name": "Teclado",                                      | {"body": "falta o no tiene un formato válido"}
            ''                                                       | {"body": "falta o no tiene un formato válido"}
            """)
    @DisplayName("Responde 400 con cada campo y su mensaje cuando el producto no es válido")
    void rejectsInvalidProduct(String product, String expectedBody) throws Exception {
        mockMvc.perform(post(PRODUCTS_URL).contentType(MediaType.APPLICATION_JSON).content(product))
                .andExpect(status().isBadRequest())
                .andExpect(content().json(expectedBody, JsonCompareMode.STRICT));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "{\"name\": \"Ana\", \"lastname\": \"Gil\", \"email\": \"ana.gil@example.com\", \"age\": 0, \"rut\": \"900123456-8\"}",
            "{\"name\": \"aaaaaaaaaaaaaaaaaaaa\", \"lastname\": \"bbbbbbbbbbbbbbbbbbbb\", \"email\": \"a@example.com\", \"age\": 110, \"rut\": \"1234567890-2\"}"})
    @DisplayName("Recibe un usuario con nombre y apellido de 3 a 20 caracteres y lo devuelve con 201")
    void createsUser(String user) throws Exception {
        mockMvc.perform(post(USERS_URL).contentType(MediaType.APPLICATION_JSON).content(user))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(user, JsonCompareMode.STRICT));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            {"name": "Al", "lastname": "Gil", "email": "a@example.com", "age": 30, "rut": "900123456-8"} | {"name": "debe tener entre 3 y 20 caracteres"}
            {"name": "aaaaaaaaaaaaaaaaaaaaa", "lastname": "Gil", "email": "a@example.com", "age": 30, "rut": "900123456-8"} | {"name": "debe tener entre 3 y 20 caracteres"}
            {"name": "    ", "lastname": "Gil", "email": "a@example.com", "age": 30, "rut": "900123456-8"} | {"name": "no puede estar vacío"}
            {"name": "Ana", "lastname": "Li", "email": "a@example.com", "age": 30, "rut": "900123456-8"} | {"lastname": "debe tener entre 3 y 20 caracteres"}
            {"name": "Ana", "lastname": "bbbbbbbbbbbbbbbbbbbbb", "email": "a@example.com", "age": 30, "rut": "900123456-8"} | {"lastname": "debe tener entre 3 y 20 caracteres"}
            {"name": "Ana", "lastname": "    ", "email": "a@example.com", "age": 30, "rut": "900123456-8"} | {"lastname": "no puede estar vacío"}
            {"name": "Ana", "lastname": "Gil", "email": "ana.example.com", "age": 30, "rut": "900123456-8"} | {"email": "debe ser un email válido"}
            {"name": "Ana", "lastname": "Gil", "email": "", "age": 30, "rut": "900123456-8"} | {"email": "no puede estar vacío"}
            {"name": "Ana", "lastname": "Gil", "email": "a@example.com", "rut": "900123456-8"} | {"age": "es obligatorio"}
            {"name": "Ana", "lastname": "Gil", "email": "a@example.com", "age": -1, "rut": "900123456-8"} | {"age": "debe ser como mínimo 0"}
            {"name": "Ana", "lastname": "Gil", "email": "a@example.com", "age": 111, "rut": "900123456-8"} | {"age": "debe ser como máximo 110"}
            {"name": "Ana", "lastname": "Gil", "email": "a@example.com", "age": "abc", "rut": "900123456-8"} | {"age": "debe ser un número entero"}
            {"name": "Ana", "lastname": "Gil", "email": "a@example.com", "age": 30} | {"rut": "no puede estar vacío"}
            {"name": "Ana", "lastname": "Gil", "email": "a@example.com", "age": 30, "rut": ""} | {"rut": "no puede estar vacío"}
            {"name": "Ana", "lastname": "Gil", "email": "a@example.com", "age": 30, "rut": "900123456-7"} | {"rut": "debe ser un RUT colombiano válido, como 900123456-8"}
            {} | {"name": "no puede estar vacío", "lastname": "no puede estar vacío", "email": "no puede estar vacío", "age": "es obligatorio", "rut": "no puede estar vacío"}
            """)
    @DisplayName("Responde 400 con cada campo y su mensaje cuando el usuario no es válido")
    void rejectsInvalidUser(String user, String expectedBody) throws Exception {
        mockMvc.perform(post(USERS_URL).contentType(MediaType.APPLICATION_JSON).content(user))
                .andExpect(status().isBadRequest())
                .andExpect(content().json(expectedBody, JsonCompareMode.STRICT));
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

    private String createProductAndGetId(String product) throws Exception {
        String body = mockMvc.perform(post(PRODUCTS_URL).contentType(MediaType.APPLICATION_JSON).content(product))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.product.id");
    }

    /** Petición con Authorization, obligatoria en user-response-entity; los demás endpoints la ignoran. */
    private static MockHttpServletRequestBuilder getAuthorized(String url) {
        return get(url).header(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba");
    }

    private static MockHttpServletRequestBuilder getAnaGomez(String url) {
        return getAuthorized(url)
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
