# first-api

Proyecto base de API REST con Spring Boot 3.5 y Java 17.

## Requisitos

- JDK 17.0.21; Maven compila el proyecto con compatibilidad Java 17
- Maven 3.6.3 o superior

## Ejecutar

```bash
mvn spring-boot:run
```

La aplicación inicia en `http://localhost:8080`.

Para generar el artefacto ejecutable:

```bash
mvn package
java -jar target/first-api-0.0.1-SNAPSHOT.jar
```
