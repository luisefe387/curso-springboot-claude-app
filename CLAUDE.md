# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Proyecto

API REST base de un curso de Spring Boot: Spring Boot 4.2.0, Java 25, Maven. Todavía no tiene lógica de negocio ni base de datos. La documentación, las descripciones de Swagger y los mensajes de commit están en español.

## Comandos

Usa el Maven Wrapper; `mvn` puede no estar instalado. En PowerShell es `.\mvnw.cmd`; en Git Bash, `./mvnw`.

```powershell
.\mvnw.cmd spring-boot:run                              # arrancar en http://localhost:8080
.\mvnw.cmd compile                                      # recompilar; DevTools reinicia la app en marcha
.\mvnw.cmd test                                         # todos los tests
.\mvnw.cmd test "-Dtest=ApplicationTests"               # una clase de test
.\mvnw.cmd test "-Dtest=ApplicationTests#contextLoads"  # un solo test
.\mvnw.cmd package                                      # tests y jar en target/
```

En PowerShell, las comillas alrededor de `-Dtest=...` son necesarias. No hay linter configurado.

Antes de arrancar la app, comprueba si ya hay una instancia en el puerto 8080: si la hay, basta con `compile` para que DevTools cargue los cambios.

## Arquitectura

- El paquete raíz es `com.luis.course.claude.springboot`. `springdoc.packages-to-scan` apunta a él, así que un controlador fuera de ese paquete no aparecería en Swagger.
- Las capas son `controller`, `service`, `repository`, `entity`, `model` (DTOs), `exception` (manejo de errores) y `validation` (validaciones personalizadas), en singular. `service`, `repository` y `entity` solo contienen un `package-info.java`.
- No hay dependencia de persistencia: `@Entity` y `JpaRepository` no están disponibles hasta añadir Spring Data JPA y una base de datos al `pom.xml`.
- Los controladores se documentan con `@Tag` y `@Operation`. `IndexController` (`GET /api/v1/greeting`) devuelve un `Map` a propósito, en lugar de un DTO o record. `GET /api/v1/greeting/user` anida los datos del usuario en un `Map`, y `GET /api/v1/greeting/user-dto` devuelve el mismo JSON con los records `MessageDto` y `UserDto`. `GET /api/v1/greeting/user-response-entity` devuelve un `ResponseEntity<MessageDto>` en JSON o XML, con las cabeceras `X-Color` (color al azar) y `X-Token` (`Bearer` con el JWT público de ejemplo de jwt.io, no es un secreto); recibe las cabeceras `X-Username` (por defecto `Anonymous`) y `Authorization`, que es obligatoria (400 si falta), no se valida y cuyo valor no debe ir al log, y las devuelve en `headers` (`HeadersDto`). En `user-dto` ese campo es `null` y se omite. `GET /api/v1/greeting/param` devuelve un `Map` con `name`, `limit` y `page` (enteros; aún no paginan nada), los tres obligatorios y validados con `spring-boot-starter-validation` en los propios parámetros (`@NotBlank`, `@Size`, `@Min`, `@Max`; 400 si no son válidos), sin `@Validated` en la clase, y añade en `date` la fecha y hora actuales. `GET /api/v1/products/{id}` (`findById`) y `GET /api/v1/code/{code}` (`findByCode`) solo devuelven el valor recibido en la ruta. `GET /api/v1/hello/{name}/{age}` saluda con dos variables de ruta. `POST /api/v1/products` recibe un `ProductDto`, lo valida con `@Valid`, le asigna un `id` nuevo (`UUID.randomUUID()` en el controlador) y responde 201 con un `ResponseEntity<ProductResponseDto>`, sin guardarlo. `POST /api/v1/users` recibe un `UserDto`, lo valida con `@Valid` y lo devuelve con 201, sin guardarlo; esas validaciones no afectan a los GET, que crean el `UserDto` en el código y sin `age` ni `rut`, que se omiten si son `null`. El `toString()` de los records devuelve JSON. Son variantes a propósito para comparar enfoques: no las unifiques.
- `ValidationExceptionHandler` (`@RestControllerAdvice`) convierte los errores de parámetros, cabeceras y campos del cuerpo en un 400 que solo contiene `{"parámetro": "mensaje"}`. Los mensajes, en español, van en el atributo `message` de cada anotación de validación. `@Rut` valida el RUT colombiano (NIT) con su dígito de verificación, trae su propio mensaje y deja los valores vacíos a `@NotBlank`.
- `jackson-dataformat-xml` (grupo `tools.jackson.dataformat`, Jackson 3) está en el classpath: los endpoints responden en XML si se pide con `?format=xml` o, sin ese parámetro, con `Accept` (los navegadores lo piden). `?format=` se configura con `spring.mvc.contentnegotiation.*`. Un endpoint nuevo con `produces` debe incluir JSON y XML, y no fijar la cabecera `Content-Type` en el código, o `format` no funcionará.
- Toda la configuración está en `src/main/resources/application.properties` (formato properties, no YAML): puerto, formato de respuesta, Jackson, DevTools, SpringDoc y Actuator.

## Available skills

| Skill | Ubicación | Qué hace |
| --- | --- | --- |
| `greeting` | `.claude/skills/greeting/SKILL.md` | Saludo amistoso con día, fecha y hora locales, y un pensamiento célebre para motivar el día |
| `calculator` | `.claude/skills/calculator/SKILL.md` | Menú para sumar, restar, multiplicar, dividir o promediar números separados por coma |

## Skills trigger rules

Invoca estos skills automáticamente con la herramienta Skill, antes de responder y sin esperar a que el usuario los nombre.

### `greeting`

Actívalo cada vez que el usuario salude, con cualquier variante, idioma o forma de escribirlo:

- "hola", "hola, ¿cómo estás?", "hola, ¿qué tal?"
- "buen día", "buenos días", "buenas tardes", "buenas noches", "buenas"
- "hey", "saludos", "hello"

Si el mensaje saluda y además pide una tarea, activa el skill y haz también la tarea. No lo actives cuando el saludo sea parte del trabajo, como al cambiar `/api/v1/greeting` o el texto "Hola, ...".

### `calculator`

Actívalo cada vez que el usuario envíe dos o más números separados por coma, aunque no pida nada más:

- "10, 5, 2", "3,4,5", "-2, 7.5, 100"
- "suma 4, 8, 15", "promedio de 7, 9, 10"

No lo actives cuando los números sean parte de otra tarea (código, CSV, puertos, versiones) o respondan a una pregunta tuya.

## Particularidades de Spring Boot 4

- El starter web es `spring-boot-starter-webmvc`, no `spring-boot-starter-web`.
- Los starters de test van por módulo: `spring-boot-starter-webmvc-test` y `spring-boot-starter-actuator-test`.

## URLs locales

- Swagger UI: `/swagger-ui.html`
- OpenAPI: `/v3/api-docs`
- Actuator: `/actuator`, con `health`, `info`, `metrics`, `env`, `beans` y `mappings` expuestos. Es una configuración de desarrollo local; hay que restringirla antes de desplegar.
