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
- Las capas son `controller`, `service`, `repository`, `entity` y `model` (DTOs), en singular. Salvo `controller`, solo contienen un `package-info.java`.
- No hay dependencia de persistencia: `@Entity` y `JpaRepository` no están disponibles hasta añadir Spring Data JPA y una base de datos al `pom.xml`.
- Los controladores se documentan con `@Tag` y `@Operation`. `HelloController` (`GET /api/hello`) devuelve un `Map` a propósito, en lugar de un DTO o record.
- Toda la configuración está en `src/main/resources/application.properties` (formato properties, no YAML): puerto, DevTools, SpringDoc y Actuator.

## Available skills

| Skill | Ubicación | Qué hace |
| --- | --- | --- |
| `greeting` | `.claude/skills/greeting/SKILL.md` | Saludo amistoso con día, fecha y hora locales, y un pensamiento célebre para motivar el día |

## Skills trigger rules

Invoca estos skills automáticamente con la herramienta Skill, antes de responder y sin esperar a que el usuario los nombre.

### `greeting`

Actívalo cada vez que el usuario salude, con cualquier variante, idioma o forma de escribirlo:

- "hola", "hola, ¿cómo estás?", "hola, ¿qué tal?"
- "buen día", "buenos días", "buenas tardes", "buenas noches", "buenas"
- "hey", "saludos", "hello"

Si el mensaje saluda y además pide una tarea, activa el skill y haz también la tarea. No lo actives cuando el saludo sea parte del trabajo, como al cambiar `/api/hello` o el texto "Hola, ...".

## Particularidades de Spring Boot 4

- El starter web es `spring-boot-starter-webmvc`, no `spring-boot-starter-web`.
- Los starters de test van por módulo: `spring-boot-starter-webmvc-test` y `spring-boot-starter-actuator-test`.

## URLs locales

- Swagger UI: `/swagger-ui.html`
- OpenAPI: `/v3/api-docs`
- Actuator: `/actuator`, con `health`, `info`, `metrics`, `env`, `beans` y `mappings` expuestos. Es una configuración de desarrollo local; hay que restringirla antes de desplegar.
