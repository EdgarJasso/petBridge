# Petstore Bridge API

Middleware/Bridge backend desarrollado con **Spring Boot 3.2.7** que expone endpoints REST propios, autentica con JWT y consume la API pública de [Swagger Petstore](https://petstore.swagger.io).

## Inicio rápido

> Asegúrate de que la app esté corriendo en `http://localhost:8080` antes de probar.

**1. Obtener JWT:**
```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{"username": "admin", "password": "admin123"}
```

**2. Consumir un endpoint protegido:**
```http
GET http://localhost:8080/api/pets/1
Authorization: Bearer <token>
```

**3. Explorar la API:**
- Swagger UI → `http://localhost:8080/swagger-ui.html`
- H2 Console → `http://localhost:8080/h2-console` · JDBC URL: `jdbc:h2:mem:petstoredb`

---

## Tecnologías

| Tecnología | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 3.2.7 |
| Build | Gradle - Groovy |
| Seguridad | Spring Security + JWT (JJWT 0.12.3) |
| Persistencia | Spring Data JPA + H2 (in-memory) |
| Documentación | Springdoc OpenAPI 2.3.0 |
| Utilidades | Lombok, Jakarta Validation |

## Requisitos

- JDK 17 o superior
- Conexión a internet (para consumir Petstore API y descargar dependencias Gradle)

## Ejecutar el proyecto

```bat
# Compilar
.\gradlew.bat clean build -x test

# Levantar
.\gradlew.bat bootRun
```

La aplicación levanta en `http://localhost:8080`.

## Arquitectura

```
com.example.petstorebridge
├── controller/     AuthController · PetController
├── service/        AuthService · PetService · TransactionLogService
├── client/         PetstoreClient (consume Petstore API externa)
├── repository/     TransactionLogRepository
├── entity/         TransactionLog
├── dto/            request/ · response/
├── security/       JwtUtil · JwtAuthenticationFilter
├── config/         AppConfig · SecurityConfig · SwaggerConfig · RestTemplateConfig
├── exception/      GlobalExceptionHandler · excepciones custom
├── mapper/         PetMapper
└── util/           TransactionIdGenerator
```

## Endpoints

### Autenticación

```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

Respuesta:
```json
{
  "transactionId": "uuid-v4",
  "dateCreated": "2026-05-23T10:00:00",
  "message": "Login successful",
  "data": {
    "token": "<jwt-token>",
    "type": "Bearer",
    "username": "admin",
    "role": "ROLE_ADMIN"
  }
}
```

### Pets (requieren JWT)

Incluir en todas las peticiones:
```
Authorization: Bearer <token>
```

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/pets` | Crear mascota |
| `GET` | `/api/pets/{id}` | Obtener mascota por ID |
| `PUT` | `/api/pets/{id}` | Actualizar mascota |
| `DELETE` | `/api/pets/{id}` | Eliminar mascota |

#### Ejemplo POST /api/pets

```http
POST http://localhost:8080/api/pets
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Firulais",
  "status": "available",
  "photoUrls": ["https://example.com/foto.jpg"],
  "category": { "id": 1, "name": "Perros" },
  "tags": [{ "id": 1, "name": "juguetón" }]
}
```

#### Ejemplo GET /api/pets/{id}

```http
GET http://localhost:8080/api/pets/1
Authorization: Bearer <token>
```

### Formato estándar de respuesta

Todos los endpoints retornan:
```json
{
  "transactionId": "550e8400-e29b-41d4-a716-446655440000",
  "dateCreated": "2026-05-23T10:15:30",
  "message": "Pet retrieved successfully",
  "data": { ... }
}
```

## Herramientas disponibles

### Swagger UI
```
http://localhost:8080/swagger-ui.html
```
Hacer clic en **Authorize** e ingresar: `Bearer <token>`

### H2 Console (base de datos en memoria)
```
http://localhost:8080/h2-console
```

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:petstoredb` |
| User Name | `sa` |
| Password | *(vacío)* |

Tabla disponible: `TRANSACTION_LOG` — registra cada operación con su `transactionId`, payload de request/response y estado.

## Seguridad

- Rutas públicas: `/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**`, `/h2-console/**`
- Rutas protegidas: `/api/**` → requiere JWT válido
- Token expira en: **24 horas**
- Usuarios en memoria:

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | `ROLE_ADMIN` |


eyJhbGciOiJIUzUxMiJ9.eyJyb2xlIjoiUk9MRV9BRE1JTiIsInN1YiI6ImFkbWluIiwiaWF0IjoxNzc5NTIwODE5LCJleHAiOjE3Nzk2MDcyMTl9.EFqTTaBcRJWyFZjhL6fhW9m2VPMGNGO4fuxn_RKrHbYKLfDJMM_RtOi5cD39RxcVkDiiCI5OMENgOpqY1S7M7A