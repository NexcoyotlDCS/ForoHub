# ForoHub API

ForoHub es una API REST desarrollada con Spring Boot 3 que implementa un sistema completo de gestión de tópicos de foro con autenticación JWT.

## 📋 Descripción del Proyecto

ForoHub es una aplicación backend que permite a los usuarios:
- Registrarse y autenticarse de forma segura con JWT
- Crear, leer, actualizar y eliminar tópicos (CRUD completo)
- Buscar tópicos por curso y año
- Listar tópicos con paginación
- Validación completa de datos con reglas de negocio

## 🚀 Tecnologías Utilizadas

- **Java 17**
- **Spring Boot 3.0.3**
- **Spring Security** - Autenticación y autorización
- **JWT (Java Web Token)** - Token de autenticación
- **Spring Data JPA** - Acceso a datos
- **PostgreSQL** - Base de datos
- **Flyway** - Migraciones de base de datos
- **Swagger/OpenAPI (SpringDoc)** - Documentación interactiva
- **Lombok** - Reducción de código boilerplate
- **Maven** - Gestor de dependencias

## 📦 Requisitos Previos

- Java 17 o superior
- PostgreSQL 12 o superior
- Maven 3.8 o superior

## ⚙️ Instalación y Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/NexcoyotlDCS/ForoHub.git
cd ForoHub
```

### 2. Configurar la base de datos

Edita el archivo `src/main/resources/application.properties`:

```properties
# DataSource
spring.datasource.url=jdbc:postgresql://localhost:5432/forohub
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
spring.datasource.driver-class-name=org.postgresql.Driver

# Seguridad JWT
api.security.secret=tu_clave_secreta_de_32_caracteres_o_mas
```

### 3. Compilar el proyecto

```bash
mvn clean install
```

### 4. Ejecutar la aplicación

```bash
mvn spring-boot:run
```

La aplicación se iniciará en `http://localhost:8080`

## 📖 Documentación Swagger/OpenAPI

Una vez que la aplicación esté ejecutándose, puedes acceder a la documentación interactiva de Swagger en:

```
http://localhost:8080/swagger-ui.html
```

**Swagger proporciona:**
- ✅ Documentación interactiva de todos los endpoints
- ✅ Parámetros y tipos de datos documentados
- ✅ Ejemplos de requests y responses
- ✅ Pruebas interactivas directamente en el navegador
- ✅ Soporte completo para autenticación JWT

**Recursos OpenAPI:**
- JSON: `http://localhost:8080/v3/api-docs`
- YAML: `http://localhost:8080/v3/api-docs.yaml`

### Cómo usar Swagger

1. **Accede a la interfaz:** `http://localhost:8080/swagger-ui.html`
2. **Registra un usuario:** Expande `POST /autenticacion/registro`
3. **Haz login:** Expande `POST /login` y copia el token JWT
4. **Autoriza la sesión:** 
   - Haz clic en el botón "Authorize" (esquina superior derecha)
   - Pega el token en formato: `Bearer {tu_token}`
5. **Prueba los endpoints:** Expande cualquier endpoint y haz clic en "Try it out"

## 📚 API Endpoints

### Autenticación

#### Registrar usuario
```http
POST /autenticacion/registro
Content-Type: application/json

{
  "login": "usuario",
  "contraseña": "123456"
}
```

**Respuesta (200 OK):**
```json
{
  "mensaje": "Usuario registrado exitosamente",
  "login": "usuario"
}
```

#### Login (Obtener token)
```http
POST /login
Content-Type: application/json

{
  "login": "usuario",
  "contraseña": "123456"
}
```

**Respuesta (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Tópicos (Requieren token JWT)

Todos los endpoints de tópicos requieren el header:
```
Authorization: Bearer {token_jwt}
```

#### Crear tópico
```http
POST /topicos
Authorization: Bearer {token}
Content-Type: application/json

{
  "titulo": "¿Cómo usar Spring Boot?",
  "mensaje": "Necesito ayuda para configurar Spring Boot",
  "autor": "Juan Pérez",
  "curso": "Spring Boot"
}
```

**Respuesta (201 Created):**
```json
{
  "id": 1,
  "titulo": "¿Cómo usar Spring Boot?",
  "mensaje": "Necesito ayuda para configurar Spring Boot",
  "fechaCreacion": "2026-03-08T20:15:30.123456",
  "status": "ABIERTO",
  "autor": "Juan Pérez",
  "curso": "Spring Boot"
}
```

#### Listar todos los tópicos
```http
GET /topicos
Authorization: Bearer {token}
```

**Respuesta (200 OK):**
```json
[
  {
    "id": 1,
    "titulo": "¿Cómo usar Spring Boot?",
    "mensaje": "Necesito ayuda para configurar Spring Boot",
    "fechaCreacion": "2026-03-08T20:15:30.123456",
    "status": "ABIERTO",
    "autor": "Juan Pérez",
    "curso": "Spring Boot"
  }
]
```

#### Buscar por curso
```http
GET /topicos?curso=Spring Boot
Authorization: Bearer {token}
```

#### Buscar por curso y año
```http
GET /topicos?curso=Spring Boot&año=2026
Authorization: Bearer {token}
```

#### Obtener tópico específico
```http
GET /topicos/1
Authorization: Bearer {token}
```

**Respuesta (200 OK):**
```json
{
  "id": 1,
  "titulo": "¿Cómo usar Spring Boot?",
  "mensaje": "Necesito ayuda para configurar Spring Boot",
  "fechaCreacion": "2026-03-08T20:15:30.123456",
  "status": "ABIERTO",
  "autor": "Juan Pérez",
  "curso": "Spring Boot"
}
```

#### Actualizar tópico (parcialmente)
```http
PUT /topicos/1
Authorization: Bearer {token}
Content-Type: application/json

{
  "titulo": "¿Cómo usar Spring Boot 3?",
  "curso": "Spring Boot Avanzado"
}
```

**Respuesta (200 OK):**
```json
{
  "id": 1,
  "titulo": "¿Cómo usar Spring Boot 3?",
  "mensaje": "Necesito ayuda para configurar Spring Boot",
  "fechaCreacion": "2026-03-08T20:15:30.123456",
  "status": "ABIERTO",
  "autor": "Juan Pérez",
  "curso": "Spring Boot Avanzado"
}
```

#### Eliminar tópico
```http
DELETE /topicos/1
Authorization: Bearer {token}
```

**Respuesta (200 OK):**
```json
{
  "mensaje": "Tópico eliminado exitosamente",
  "id": 1,
  "timestamp": "2026-03-08T20:20:00.123456",
  "status": 200
}
```

## 🔐 Autenticación y Autorización

### Sistema JWT

- **Generación de token:** Se genera al hacer login
- **Validación:** Se valida en cada solicitud mediante `FiltroSeguridad`
- **Expiración:** El token expira en 2 horas
- **Algoritmo:** HMAC256

### Header de Autenticación

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Errores de Autenticación

**Sin token o token inválido (403 Forbidden):**
```json
{
  "error": "No tiene permisos"
}
```

## 📋 Reglas de Negocio

1. **Campos obligatorios:** Título, mensaje, autor y curso son obligatorios
2. **Tópicos duplicados:** No se permite crear tópicos con el mismo título y mensaje
3. **Validación de ID:** Se valida que el tópico exista antes de actualizar o eliminar
4. **Autenticación:** Todos los endpoints de tópicos requieren autenticación JWT
5. **Estado del tópico:** Por defecto, los nuevos tópicos tienen estado "ABIERTO"

## 🗄️ Estructura de Base de Datos

### Tabla: usuarios
```sql
CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    contraseña VARCHAR(255) NOT NULL
);
```

### Tabla: topicos
```sql
CREATE TABLE topicos (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    mensaje TEXT NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL,
    autor VARCHAR(255) NOT NULL,
    curso VARCHAR(255) NOT NULL
);
```


## 🧪 Pruebas con Insomnia

### 1. Registrar usuario
```bash
POST http://localhost:8080/autenticacion/registro

{
  "login": "admin",
  "contraseña": "123456"
}
```

### 2. Hacer login
```bash
POST http://localhost:8080/login

{
  "login": "admin",
  "contraseña": "123456"
}
```

Copiar el token de la respuesta.

### 3. Crear tópico
```bash
POST http://localhost:8080/topicos
Authorization: Bearer {token_copiado}

{
  "titulo": "Mi primer tópico",
  "mensaje": "Este es mi primer mensaje",
  "autor": "Admin",
  "curso": "Spring Boot"
}
```

### 4. Listar tópicos
```bash
GET http://localhost:8080/topicos
Authorization: Bearer {token_copiado}
```

## 📱 Pruebas con Swagger

La forma más sencilla de probar la API es usar la documentación interactiva de Swagger:

1. Accede a `http://localhost:8080/swagger-ui.html`
2. Haz clic en "Try it out" en cualquier endpoint
3. Completa los parámetros necesarios
4. Haz clic en "Execute" para probar el endpoint

**Para endpoints protegidos:**
1. Primero prueba POST `/login` para obtener un token
2. Haz clic en el botón "Authorize" (candado en la esquina superior derecha)
3. Introduce el token con formato: `Bearer {token}`
4. Ya puedes probar todos los endpoints protegidos

## 🐛 Manejo de Errores

La API devuelve respuestas de error descriptivas:

**Validación fallida (400 Bad Request):**
```json
{
  "timestamp": "2026-03-08T20:30:00.123456",
  "status": 400,
  "error": "Validación fallida",
  "message": "Existen campos inválidos o vacíos",
  "errores": {
    "titulo": "El título es obligatorio",
    "mensaje": "El mensaje es obligatorio"
  },
  "path": "/topicos"
}
```

**Tópico duplicado (409 Conflict):**
```json
{
  "message": "Ya existe un tópico con el mismo título y mensaje",
  "error": "Conflicto - Tópico Duplicado",
  "status": 409,
  "timestamp": "2026-03-08T20:35:00.123456",
  "path": "/topicos"
}
```

**Recurso no encontrado (404 Not Found):**
```json
{
  "message": "Tópico con ID 999 no encontrado",
  "error": "Recurso no encontrado",
  "status": 404,
  "timestamp": "2026-03-08T20:40:00.123456",
  "path": "/topicos"
}
```

**Sin autenticación (403 Forbidden):**
```json
{
  "error": "No tiene permisos"
}
```

## 📝 Notas Importantes

- Los tokens JWT expiran en 2 horas
- Las contraseñas se almacenan hasheadas con BCrypt
- La base de datos se crea automáticamente al iniciar la aplicación
- Las migraciones se ejecutan automáticamente con Flyway

## 👨‍💻 Autor

Desarrollado como parte del desafío de selección de Alura.

## 📄 Licencia

Este proyecto está bajo licencia MIT.
