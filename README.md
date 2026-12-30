# 1-spring-app

API REST de ejemplo con Spring Boot 4 y Java 25, creada como proyecto base de un curso de Spring Boot con Claude Code.

Incluye un endpoint de saludo, documentación interactiva con Swagger UI, monitoreo con Actuator y reinicio automático con DevTools. Todavía no tiene lógica de negocio ni base de datos.

## Tecnologías

| Tecnología | Versión | Uso |
| --- | --- | --- |
| Java | 25 | Lenguaje |
| Spring Boot | 4.2.0 | Framework |
| Spring Web MVC | Gestionada por Spring Boot | API REST |
| Spring Boot Actuator | Gestionada por Spring Boot | Estado y métricas de la aplicación |
| Spring Boot DevTools | Gestionada por Spring Boot | Reinicio automático en desarrollo |
| Spring Validation | Gestionada por Spring Boot | Validación de parámetros |
| Jackson XML | Gestionada por Spring Boot | Respuestas en XML |
| SpringDoc OpenAPI | 3.2.1 | Documentación y Swagger UI |
| Maven | Wrapper incluido | Compilación y dependencias |

## Requisitos

- JDK 25
- Git

No hace falta instalar Maven: el proyecto incluye Maven Wrapper.

## Cómo ejecutarlo

```bash
git clone https://github.com/luisefe387/curso-springboot-claude-app.git
cd curso-springboot-claude-app
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
sh mvnw spring-boot:run
```

La aplicación arranca en <http://localhost:8080>.

## Endpoints de ejemplo

### Saludo

`GET /api/v1/greeting`

| Parámetro | Tipo | Obligatorio | Valor por defecto |
| --- | --- | --- | --- |
| `name` | query | No | `Mundo` |

```bash
curl "http://localhost:8080/api/v1/greeting?name=Luis"
```

```json
{
  "message": "Hola, Luis! Como estas?",
  "name": "Luis",
  "timestamp": "2026-12-17T17:49:13.7295008"
}
```

### Saludo a un usuario

`GET /api/v1/greeting/user`

| Parámetro | Tipo | Obligatorio | Valor por defecto |
| --- | --- | --- | --- |
| `name` | query | No | `Juan` |
| `lastname` | query | No | `Pérez` |
| `email` | query | No | `juan.perez@example.com` |

```bash
curl "http://localhost:8080/api/v1/greeting/user?name=Ana&lastname=Gomez&email=ana.gomez@example.com"
```

```json
{
  "message": "Hola, Ana Gomez! Como estas?",
  "user": {
    "name": "Ana",
    "lastname": "Gomez",
    "email": "ana.gomez@example.com"
  },
  "timestamp": "2026-12-24T18:40:00.1234567"
}
```

### Saludo a un usuario con DTO

`GET /api/v1/greeting/user-dto`

Recibe los mismos parámetros y devuelve la misma estructura que `/api/v1/greeting/user`, pero con records inmutables en lugar de `Map`: `MessageDto` para la respuesta y `UserDto` para el usuario. Sus valores por defecto son `Luis`, `Pedroza` y `luis.pedroza@example.com`.

### Saludo a un usuario con ResponseEntity

`GET /api/v1/greeting/user-response-entity`

Recibe los mismos parámetros que `/api/v1/greeting/user-dto`, pero el método devuelve un `ResponseEntity<MessageDto>` con dos cabeceras personalizadas:

| Cabecera | Valor |
| --- | --- |
| `X-Color` | Un color al azar en cada petición, por ejemplo `blue` |
| `X-Token` | `Bearer` seguido de un JWT público de ejemplo, sin validez como credencial |

También recibe dos cabeceras en la petición:

| Cabecera | Obligatoria | Uso |
| --- | --- | --- |
| `X-Username` | No; por defecto `Anonymous` | Nombre de usuario; también se escribe en el log |
| `Authorization` | Sí; si falta, responde 400 | Credencial, por ejemplo `Bearer <token>`; el log solo indica si llegó y el token no se valida |

Para enviarlas y ver las de la respuesta:

```bash
curl -i -H "X-Username: luis" -H "Authorization: Bearer mi-token" "http://localhost:8080/api/v1/greeting/user-response-entity"
```

La respuesta incluye las cabeceras recibidas en `headers`:

```json
{
  "message": "Hola, Luis Pedroza! Como estas?",
  "user": {
    "name": "Luis",
    "lastname": "Pedroza",
    "email": "luis.pedroza@example.com"
  },
  "headers": {
    "username": "luis",
    "authorization": "Bearer mi-token"
  },
  "timestamp": "2026-12-28T17:00:00.1234567"
}
```

Devolver `Authorization` solo sirve como ejemplo: en una aplicación real no se debe incluir una credencial en la respuesta.

### Saludo con parámetro

`GET /api/v1/greeting/param`

Devuelve un `Map` con el saludo, los parámetros recibidos y la fecha y hora actuales.

| Parámetro | Tipo | Obligatorio | Validación |
| --- | --- | --- | --- |
| `name` | query | Sí | De 4 a 14 caracteres; no puede tener solo espacios |
| `limit` | query (entero) | Sí | De 5 a 50 |
| `page` | query (entero) | Sí | 0 o más |

Si falta alguno o no es válido, responde 400. Todavía no hay datos que paginar: solo se devuelven en la respuesta.

```bash
curl "http://localhost:8080/api/v1/greeting/param?name=Luis&limit=25&page=3"
```

```json
{
  "message": "Hola, Luis! Como estas?",
  "name": "Luis",
  "limit": 25,
  "page": 3,
  "date": "2026-12-28T21:40:00.1234567"
}
```

### Producto por ID

`GET /api/v1/products/{id}`

Recibe el ID en la ruta, como número entero de 1 a 45, y lo devuelve. Todavía no busca ningún producto.

```bash
curl "http://localhost:8080/api/v1/products/15"
```

```json
{
  "productId": 15
}
```

### Producto por código

`GET /api/v1/code/{code}`

Recibe el código en la ruta, como texto de 3 a 10 caracteres, y lo devuelve. Todavía no busca ningún producto.

```bash
curl "http://localhost:8080/api/v1/code/ABC123"
```

```json
{
  "code": "ABC123"
}
```

### Saludo con nombre y edad

`GET /api/v1/hello/{name}/{age}`

Recibe en la ruta el nombre, de 3 a 18 caracteres y no solo espacios, y la edad, un número entero de 0 a 110.

```bash
curl "http://localhost:8080/api/v1/hello/Luis/30"
```

```json
{
  "message": "Hola, Luis! Tienes 30 años.",
  "name": "Luis",
  "age": 30
}
```

### Crear producto

`POST /api/v1/products`

Recibe un `ProductDto` en el cuerpo de la petición y responde 201 con un `ProductResponseDto`, que contiene un mensaje y el producto completo. El servidor asigna a cada producto un `id` único (UUID); no hace falta enviarlo y, si el cliente envía uno, se reemplaza. El producto recibido se escribe en el log en JSON. Todavía no lo guarda.

| Campo | Tipo | Validación |
| --- | --- | --- |
| `name` | Texto | Obligatorio, no solo espacios, de 4 a 40 caracteres |
| `price` | Decimal | Obligatorio, mayor que 2, hasta 10 dígitos enteros y 6 decimales |
| `quantity` | Entero | Obligatorio, mayor que 1 |

```bash
curl -i -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Teclado", "price": 49.99, "quantity": 3}'
```

```json
{
  "message": "Producto recibido",
  "product": {
    "id": "3f1c2b9e-8d47-4a52-9c61-0e7b5a4d2f18",
    "name": "Teclado",
    "price": 49.99,
    "quantity": 3
  }
}
```

### Crear usuario

`POST /api/v1/users`

Recibe un `UserDto` en el cuerpo de la petición y lo devuelve con el estado 201. Todavía no lo guarda.

| Campo | Validación |
| --- | --- |
| `name` | Obligatorio, no solo espacios, de 3 a 20 caracteres |
| `lastname` | Obligatorio, no solo espacios, de 3 a 20 caracteres |
| `email` | Obligatorio, con formato de email |
| `age` | Obligatorio, número entero de 0 a 110 |
| `rut` | Obligatorio, número del RUT colombiano (NIT): de 6 a 10 dígitos, sin puntos, un guion y el dígito de verificación correcto |

```bash
curl -i -X POST "http://localhost:8080/api/v1/users" \
  -H "Content-Type: application/json" \
  -d '{"name": "Ana", "lastname": "Gomez", "email": "ana.gomez@example.com", "age": 30, "rut": "900123456-8"}'
```

```json
{
  "name": "Ana",
  "lastname": "Gomez",
  "email": "ana.gomez@example.com",
  "age": 30,
  "rut": "900123456-8"
}
```

### Errores de validación

Si un parámetro, una cabecera obligatoria o un campo del cuerpo falta o no es válido, la respuesta es un 400 que solo contiene cada nombre con su mensaje. Por ejemplo, para `/api/v1/greeting/param?name=Ana&limit=4&page=0`:

```json
{
  "name": "debe tener entre 4 y 14 caracteres",
  "limit": "debe ser como mínimo 5"
}
```

Si falta un parámetro o no tiene el tipo correcto, solo se informa el primero.

### Elegir el formato de la respuesta

Agrega el parámetro `format` a la URL:

```bash
curl -H "Authorization: Bearer mi-token" "http://localhost:8080/api/v1/greeting/user-response-entity?format=json"
curl -H "Authorization: Bearer mi-token" "http://localhost:8080/api/v1/greeting/user-response-entity?format=xml"
```

Sin `format` se usa la cabecera `Accept`; si tampoco indica un formato, la respuesta es JSON. Los navegadores piden XML en esa cabecera.

Funciona en todos los endpoints de ejemplo. Un formato desconocido responde 406.

## Documentación y monitoreo

Con la aplicación en marcha:

| Recurso | URL |
| --- | --- |
| Swagger UI | <http://localhost:8080/swagger-ui.html> |
| Especificación OpenAPI | <http://localhost:8080/v3/api-docs> |
| Estado de la aplicación | <http://localhost:8080/actuator/health> |
| Información de la aplicación | <http://localhost:8080/actuator/info> |
| Métricas | <http://localhost:8080/actuator/metrics> |

Actuator también expone `env`, `beans` y `mappings`. Esta configuración está pensada para desarrollo local; conviene restringirla antes de desplegar la aplicación.

## Estructura del proyecto

```text
src/main/java/com/luis/course/claude/springboot
├── Application.java   Clase principal
├── controller/        Controladores REST
├── entity/            Entidades del dominio (sin clases todavía)
├── exception/         Manejo de errores de la API
├── model/             Modelos y DTOs
├── repository/        Acceso a datos (sin clases todavía)
├── service/           Lógica de negocio (sin clases todavía)
└── validation/        Validaciones personalizadas
```

La configuración está en `src/main/resources/application.properties`.

## Reinicio automático

DevTools reinicia la aplicación cuando cambian las clases compiladas. Activa la compilación automática en tu IDE o recompila desde otra terminal:

```powershell
.\mvnw.cmd compile
```

## Tests y empaquetado

Este comando ejecuta los tests y genera el jar en `target/`:

```powershell
.\mvnw.cmd package
```

Para ejecutar el jar:

```bash
java -jar target/1-spring-app-0.0.1-SNAPSHOT.jar
```
