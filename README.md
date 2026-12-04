# learning-spring-boot

API REST de aprendizaje construida con Java 17 y Spring Boot 3.5.16. El módulo Users demuestra una arquitectura por capas y almacena los datos temporalmente en memoria; los usuarios se pierden al reiniciar la aplicación.

## Requisitos

- JDK 17 (el entorno usado para generar el proyecto tiene Temurin 17.0.21).
- Maven Wrapper incluido (`./mvnw`); no es necesario instalar Maven aparte.

## Tecnologías

- Java 17 y Spring Boot 3.5.16.
- Spring Web y Spring Boot Actuator.
- Jakarta Bean Validation.
- JUnit 5, Mockito y MockMvc mediante Spring Boot Test.
- Maven.

## Ejecutar

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

En Windows:

```bat
mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`. El health check de Actuator está en `http://localhost:8080/actuator/health`.

## Endpoints de usuarios

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/users` | 200 y lista de usuarios |
| GET | `/api/v1/users/{id}` | 200 o 404 |
| POST | `/api/v1/users` | 201 y usuario creado; 400 si la entrada es inválida; 409 si el email existe |
| PUT | `/api/v1/users/{id}` | 200, 400, 404 o 409 |
| DELETE | `/api/v1/users/{id}` | 204 o 404 |

`firstName`, `lastName` y `email` son obligatorios. `email` debe tener formato válido y ser único sin distinguir mayúsculas y minúsculas. El campo `active` es booleano y vale `false` si se omite.

## Ejemplos HTTP

Crear usuario:

```bash
curl -i -X POST http://localhost:8080/api/v1/users \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"Ana","lastName":"Pérez","email":"ana@example.com","active":true}'
```

Consultar todos o uno por ID:

```bash
curl -i http://localhost:8080/api/v1/users
curl -i http://localhost:8080/api/v1/users/1
```

Actualizar y eliminar:

```bash
curl -i -X PUT http://localhost:8080/api/v1/users/1 \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"Ana María","lastName":"Pérez","email":"ana@example.com","active":true}'
curl -i -X DELETE http://localhost:8080/api/v1/users/1
```

## Arquitectura

El código de la API vive bajo `com.learning.springboot` y se divide en `controller`, `service/impl`, `repository`, `entity`, `dto/request`, `dto/response`, `exception`, `mapper` y `config`. Cada módulo futuro puede mantener esta organización por responsabilidad.

## Pruebas

```bash
./mvnw test
```

Empaquetar:

```bash
./mvnw package
```
