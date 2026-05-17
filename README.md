# Proyecto S3 · Guía de ejecución paso a paso

Este documento explica cómo ejecutar el proyecto completo, tanto **en local** como **con Docker Compose**.

## 1. ¿Qué contiene el proyecto?

El repositorio está compuesto por 4 microservicios Spring Boot:

| Servicio | Descripción | Puerto |
|---|---|---:|
| `auth-service` | Autenticación y validación de tokens JWT | 8081 |
| `estudiantes-service` | CRUD de estudiantes protegido con JWT | 8082 |
| `cursos-service` | CRUD de cursos protegido con JWT | 8083 |
| `matriculas-service` | Gestión de matrículas con comunicación entre servicios (OpenFeign) | 8084 |

## 2. Requisitos previos

Antes de ejecutar el proyecto, verifica que tengas instalado:

- **Java 21** (Eclipse Temurin recomendado)
- **Maven 3.9+**
- **Docker Desktop** o Docker Engine + Docker Compose
- Un IDE como IntelliJ IDEA o VS Code

Comandos para validar el entorno:

```bash
java -version
mvn -version
docker --version
docker compose version
```

## 3. Estructura general del proyecto

```text
proyecto-s3/
├── auth-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/co/edu/authservice/
│       ├── config/          # SecurityConfig, OpenApiConfig, DataSeeder
│       ├── controller/      # AuthController, GlobalExceptionHandler
│       ├── dto/             # LoginRequest, LoginResponse, TokenValidationResponse
│       ├── exception/       # InvalidCredentialsException, InvalidTokenException
│       ├── model/           # Usuario (entidad JPA)
│       ├── repository/      # UsuarioRepository
│       ├── service/         # AuthService, AuthServiceImpl
│       └── util/            # JwtUtils (generación y validación de JWT)
├── estudiantes-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/co/edu/estudiantesservice/
│       ├── api/             # ApiResponse, ResponseBuilder, ApiErrorResponse
│       ├── client/          # AuthClient (OpenFeign)
│       ├── config/          # SecurityConfig, OpenApiConfig, DataSeeder
│       ├── controller/      # EstudianteController, GlobalExceptionHandler
│       ├── dto/             # EstudianteDTO, EstudianteCreateDTO, TokenValidationResponse
│       ├── exception/       # NotFoundException, BusinessException
│       ├── handler/         # EstudianteHandler
│       ├── model/           # Estudiante (entidad JPA)
│       ├── repository/      # EstudianteRepository
│       ├── security/        # AuthValidationFilter, CustomAuthenticationEntryPoint, CustomAccessDeniedHandler
│       └── service/         # EstudianteService, EstudianteServiceImpl
├── cursos-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/co/edu/cursosservice/
│       ├── api/             # ApiResponse, ResponseBuilder, ApiErrorResponse
│       ├── client/          # AuthClient (OpenFeign)
│       ├── config/          # SecurityConfig, OpenApiConfig, DataSeeder
│       ├── controller/      # CursoController, GlobalExceptionHandler
│       ├── dto/             # CursoDTO, CursoCreateDTO, TokenValidationResponse
│       ├── exception/       # NotFoundException, BusinessException
│       ├── handler/         # CursoHandler
│       ├── model/           # Curso (entidad JPA)
│       ├── repository/      # CursoRepository
│       ├── security/        # AuthValidationFilter, CustomAuthenticationEntryPoint, CustomAccessDeniedHandler
│       └── service/         # CursoService, CursoServiceImpl
├── matriculas-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/co/edu/matriculasservice/
│       ├── api/             # ApiResponse, ResponseBuilder, ApiErrorResponse
│       ├── client/          # AuthClient, EstudiantesClient, CursosClient (OpenFeign)
│       ├── config/          # SecurityConfig, OpenApiConfig, FeignAuthPropagationConfig
│       ├── controller/      # MatriculaController, GlobalExceptionHandler
│       ├── dto/             # MatriculaDTO, MatriculaCreateDTO, EstudianteDTO, CursoDTO, TokenValidationResponse, RemoteApiResponse
│       ├── exception/       # NotFoundException, BusinessException, RemoteServiceException
│       ├── handler/         # MatriculaHandler
│       ├── model/           # Matricula (entidad JPA)
│       ├── repository/      # MatriculaRepository
│       ├── security/        # AuthValidationFilter, CustomAuthenticationEntryPoint, CustomAccessDeniedHandler
│       └── service/         # MatriculaService, MatriculaServiceImpl
├── docker-compose.yml       # Orquestación de los 4 servicios
├── index.html               # Portal de instrucciones
├── instrucciones/           # Guías HTML del proyecto
└── README.md                # Este archivo
```

## 4. Dockerfile por servicio

Cada servicio tiene su propio `Dockerfile` basado en `eclipse-temurin:21-jre`:

```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
EXPOSE <puerto>
ENTRYPOINT ["java","-jar","/app/app.jar"]
```

Los Dockerfiles están ubicados en:
- `auth-service/Dockerfile`
- `estudiantes-service/Dockerfile`
- `cursos-service/Dockerfile`
- `matriculas-service/Dockerfile`

## 5. docker-compose.yml

El archivo `docker-compose.yml` orquesta los 4 servicios:

```yaml
services:
  auth-service:
    build: ./auth-service
    container_name: auth-service
    ports:
      - "8081:8081"

  estudiantes-service:
    build: ./estudiantes-service
    container_name: estudiantes-service
    environment:
      AUTH_SERVICE_URL: http://auth-service:8081
    depends_on:
      - auth-service
    ports:
      - "8082:8082"

  cursos-service:
    build: ./cursos-service
    container_name: cursos-service
    environment:
      AUTH_SERVICE_URL: http://auth-service:8081
    depends_on:
      - auth-service
    ports:
      - "8083:8083"

  matriculas-service:
    build: ./matriculas-service
    container_name: matriculas-service
    environment:
      AUTH_SERVICE_URL: http://auth-service:8081
      ESTUDIANTES_SERVICE_URL: http://estudiantes-service:8082
      CURSOS_SERVICE_URL: http://cursos-service:8083
    depends_on:
      - auth-service
      - estudiantes-service
      - cursos-service
    ports:
      - "8084:8084"
```

## 6. Ejecución en local, paso a paso

### Paso 1. Abrir el proyecto

Abre la carpeta raíz del proyecto en tu IDE.

### Paso 2. Compilar cada servicio

Desde la carpeta raíz, ejecuta:

```bash
cd auth-service && mvn clean package -DskipTests && cd ..
cd estudiantes-service && mvn clean package -DskipTests && cd ..
cd cursos-service && mvn clean package -DskipTests && cd ..
cd matriculas-service && mvn clean package -DskipTests && cd ..
```

> Este paso es importante incluso si luego usarás Docker, porque los `Dockerfile` copian el `.jar` desde la carpeta `target/`.

### Paso 3. Levantar los servicios en este orden

#### 3.1 auth-service

```bash
cd auth-service
mvn spring-boot:run
```

#### 3.2 estudiantes-service

En otra terminal:

```bash
cd estudiantes-service
mvn spring-boot:run
```

#### 3.3 cursos-service

En otra terminal:

```bash
cd cursos-service
mvn spring-boot:run
```

#### 3.4 matriculas-service

En otra terminal:

```bash
cd matriculas-service
mvn spring-boot:run
```

## 7. URLs de Swagger

Una vez levantados los servicios, puedes abrir Swagger en:

| Servicio | URL |
|---|---|
| Auth | `http://localhost:8081/swagger-ui/index.html` |
| Estudiantes | `http://localhost:8082/swagger-ui/index.html` |
| Cursos | `http://localhost:8083/swagger-ui/index.html` |
| Matrículas | `http://localhost:8084/swagger-ui/index.html` |

Cada servicio incluye documentación completa con `@Operation`, `@ApiResponses`, `@Tag` y `@Schema` en español para todos los endpoints y DTOs.

## 8. Consola H2

Si necesitas revisar la base de datos en memoria de cada servicio:

| Servicio | URL |
|---|---|
| Auth | `http://localhost:8081/h2-console` |
| Estudiantes | `http://localhost:8082/h2-console` |
| Cursos | `http://localhost:8083/h2-console` |
| Matrículas | `http://localhost:8084/h2-console` |

Parámetros generales de conexión:

- **Driver:** `org.h2.Driver`
- **User Name:** `sa`
- **Password:** vacío

Cada servicio tiene su propia URL JDBC interna definida en su `application.yaml`.

## 9. Usuarios de prueba

El `auth-service` carga automáticamente estos usuarios:

| Usuario | Contraseña | Rol |
|---|---|---|
| admin | admin123 | ADMIN |
| docente | docente123 | DOCENTE |
| estudiante | estudiante123 | ESTUDIANTE |

## 10. Datos semilla

### estudiantes-service

Se registra automáticamente un estudiante de ejemplo:

- Nombre: Ana Martínez
- Email: `ana@correo.edu`
- Edad: 19

### cursos-service

Se registra automáticamente un curso de ejemplo:

- Código: `IS3-001`
- Nombre: `Ingeniería de Software III`
- Créditos: 4

## 11. Matriz de control de acceso por roles

| Endpoint | ADMIN | DOCENTE | ESTUDIANTE |
|---|---|---|---|
| `GET /api/estudiantes` | Sí | Sí | No |
| `POST /api/estudiantes` | Sí | No | No |
| `PUT /api/estudiantes/{id}` | Sí | No | No |
| `DELETE /api/estudiantes/{id}` | Sí | No | No |
| `GET /api/cursos` | Sí | Sí | Sí |
| `POST /api/cursos` | Sí | No | No |
| `PUT /api/cursos/{id}` | Sí | No | No |
| `DELETE /api/cursos/{id}` | Sí | No | No |
| `GET /api/matriculas` | Sí | Sí | No |
| `POST /api/matriculas` | Sí | No | No |
| `PUT /api/matriculas/{id}/anular` | Sí | No | No |

## 12. Flujo recomendado de prueba en Swagger

### Paso 1. Hacer login

Abre: `http://localhost:8081/swagger-ui/index.html`

Usa el endpoint `POST /auth/login` con este JSON:

```json
{
  "username": "admin",
  "password": "admin123"
}
```

Copia el valor del token que devuelve la respuesta.

### Paso 2. Probar estudiantes-service

Abre: `http://localhost:8082/swagger-ui/index.html`

Haz clic en **Authorize** y pega:

```text
Bearer TU_TOKEN_AQUI
```

Pruebas sugeridas:

- `GET /api/estudiantes`
- `POST /api/estudiantes`
- `PUT /api/estudiantes/{id}`
- `DELETE /api/estudiantes/{id}`

### Paso 3. Probar cursos-service

Abre: `http://localhost:8083/swagger-ui/index.html`

Usa el mismo token y prueba:

- `GET /api/cursos`
- `POST /api/cursos`
- `PUT /api/cursos/{id}`
- `DELETE /api/cursos/{id}`

### Paso 4. Probar matriculas-service

Abre: `http://localhost:8084/swagger-ui/index.html`

Usa el mismo token y prueba:

- `GET /api/matriculas`
- `POST /api/matriculas`

Ejemplo de registro de matrícula:

```json
{
  "estudianteId": 1,
  "cursoId": 1
}
```

## 13. Ejecución con Docker Compose

### Paso 1. Compilar primero los `.jar`

Debes ejecutar estos comandos antes de levantar Docker:

```bash
cd auth-service && mvn clean package -DskipTests && cd ..
cd estudiantes-service && mvn clean package -DskipTests && cd ..
cd cursos-service && mvn clean package -DskipTests && cd ..
cd matriculas-service && mvn clean package -DskipTests && cd ..
```

### Paso 2. Levantar el sistema

Desde la raíz del proyecto:

```bash
docker compose up --build
```

### Paso 3. Verificar que los contenedores estén arriba

```bash
docker ps
```

Deberías ver contenedores con nombres parecidos a:

- `auth-service`
- `estudiantes-service`
- `cursos-service`
- `matriculas-service`

### Paso 4. Probar Swagger

Las URLs siguen siendo las mismas:

- `http://localhost:8081/swagger-ui/index.html`
- `http://localhost:8082/swagger-ui/index.html`
- `http://localhost:8083/swagger-ui/index.html`
- `http://localhost:8084/swagger-ui/index.html`

## 14. Variables de entorno usadas por Docker

Docker Compose inyecta estas variables:

### estudiantes-service
- `AUTH_SERVICE_URL=http://auth-service:8081`

### cursos-service
- `AUTH_SERVICE_URL=http://auth-service:8081`

### matriculas-service
- `AUTH_SERVICE_URL=http://auth-service:8081`
- `ESTUDIANTES_SERVICE_URL=http://estudiantes-service:8082`
- `CURSOS_SERVICE_URL=http://cursos-service:8083`

## 15. Arquitectura de seguridad

### Flujo de autenticación

```
Cliente → POST /auth/login → auth-service → devuelve JWT
Cliente → GET /api/estudiantes (con Bearer token) → estudiantes-service
  → AuthValidationFilter llama a auth-service via Feign: GET /auth/validate
  → auth-service valida JWT, devuelve {valid, username, role}
  → El filtro establece SecurityContext con las autoridades
  → Spring Security verifica la autorización basada en roles
  → El controller procesa la petición
```

### Respuestas de seguridad esperadas

Si intentas acceder sin token o con token inválido, los servicios protegidos responden con una estructura uniforme:

```json
{
  "success": false,
  "message": "Debe enviar un token Bearer válido",
  "errorCode": "AUTH_HEADER_MISSING",
  "status": 401,
  "path": "/api/recurso",
  "timestamp": "2026-04-11T15:30:00"
}
```

Si el token es válido pero el rol no tiene permisos suficientes, la respuesta esperada es `403`.

### Componentes de seguridad por servicio protegido

Cada servicio protegido (estudiantes, cursos, matrículas) incluye:

- `AuthValidationFilter` — Filtro que valida el JWT llamando a auth-service via OpenFeign
- `CustomAuthenticationEntryPoint` — Respuesta JSON 401 personalizada
- `CustomAccessDeniedHandler` — Respuesta JSON 403 personalizada
- `CustomAuthenticationException` — Excepción personalizada con código de error

## 16. Comunicación entre servicios

El `matriculas-service` utiliza OpenFeign para comunicarse con los demás servicios:

| Cliente | Servicio destino | Endpoint | Propósito |
|---|---|---|---|
| `AuthClient` | auth-service | `GET /auth/validate` | Validar token JWT |
| `EstudiantesClient` | estudiantes-service | `GET /api/estudiantes/{id}` | Verificar existencia del estudiante |
| `CursosClient` | cursos-service | `GET /api/cursos/{id}` | Verificar existencia del curso |

La configuración `FeignAuthPropagationConfig` propaga automáticamente el encabezado `Authorization` a las llamadas Feign salientes.

## 17. Secuencia mínima de validación

Para demostrar que el proyecto corre correctamente, valida al menos esto:

1. Login exitoso con `admin`.
2. Login fallido con contraseña incorrecta.
3. Acceso rechazado sin token a estudiantes, cursos o matrículas.
4. Acceso exitoso con token válido.
5. Creación de estudiante con rol `ADMIN`.
6. Creación de curso con rol `ADMIN`.
7. Registro de matrícula válido.
8. Intento de matrícula con estudiante inexistente.
9. Intento de matrícula duplicada.
10. Intento de acceso con rol insuficiente.

## 18. Problemas comunes

### Error: no encuentra el `.jar` al construir Docker

**Causa:** no compilaste el servicio antes.

**Solución:**

```bash
mvn clean package -DskipTests
```

Hazlo en cada módulo.

### Error: `Connection refused` entre servicios

**Causa:** `auth-service`, `estudiantes-service` o `cursos-service` todavía no está arriba.

**Solución:**

- Verifica que todos estén corriendo.
- Espera unos segundos y vuelve a probar.
- Revisa la terminal de cada servicio.

### Error 401 en servicios protegidos

**Causa posible:**

- No enviaste el encabezado `Authorization`.
- El token expiró.
- El token no tiene formato `Bearer ...`.

### Error 403

**Causa posible:**

- El usuario sí está autenticado, pero no tiene el rol suficiente para ese endpoint.

## 19. Comandos útiles

### Detener servicios en Docker

```bash
docker compose down
```

### Reconstruir desde cero

```bash
docker compose down
cd auth-service && mvn clean package -DskipTests && cd ..
cd estudiantes-service && mvn clean package -DskipTests && cd ..
cd cursos-service && mvn clean package -DskipTests && cd ..
cd matriculas-service && mvn clean package -DskipTests && cd ..
docker compose up --build
```

---

Si quieres complementar este README, la carpeta `instrucciones/` incluye las páginas HTML del proyecto, la guía general, la guía de seguridad y la explicación por cada módulo.
