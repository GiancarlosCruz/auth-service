# AuthService

Servicio de autenticación para el sistema bancario, construido con Spring Boot y WebFlux.

## Descripción

Este microservicio maneja la autenticación de usuarios, incluyendo registro, login y validación de tokens JWT. Utiliza MongoDB reactivo para el almacenamiento de datos y está integrado con Eureka para el descubrimiento de servicios.

## Tecnologías

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring WebFlux** (para APIs reactivas)
- **Spring Security**
- **Spring Data MongoDB Reactive**
- **JWT (JJWT 0.12.5)**
- **Spring Cloud Config**
- **Netflix Eureka Client**
- **Lombok**
- **Docker**

## Requisitos Previos

- Java 17 o superior
- Maven 3.6+
- MongoDB (para desarrollo local)
- Config Server (opcional, puerto 8888)
- Eureka Server (opcional, puerto 8761)

## Configuración

El servicio se configura a través de `application.yaml`. Las configuraciones principales incluyen:

- Conexión a Config Server: `http://localhost:8888`
- Registro en Eureka: `http://localhost:8761/eureka/`
- Base de datos MongoDB (configurada vía Config Server)

## Construcción y Ejecución

### Construir con Maven

```bash
mvn clean package
```

### Ejecutar localmente

```bash
java -jar target/authservice-0.0.1-SNAPSHOT.jar
```

### Ejecutar con Docker

1. Construir la imagen:
```bash
docker build -t authservice .
```

2. Ejecutar el contenedor:
```bash
docker run -p 8086:8086 authservice
```

## Endpoints de la API

### Registro de Usuario
- **POST** `/api/v1/auth/register`
- Cuerpo: `RegisterRequest` (username, email, password)
- Respuesta: `AuthResponse` (accessToken, refreshToken)

### Login
- **POST** `/api/v1/auth/login`
- Cuerpo: `LoginRequest` (username, password)
- Respuesta: `AuthResponse` (accessToken, refreshToken)

### Validación de Token
- **GET** `/api/v1/auth/validate`
- Header: `Authorization: Bearer <token>`
- Respuesta: `true` si válido, `false` si no

## Arquitectura

- **Controller**: `AuthController` - Maneja las solicitudes HTTP
- **Service**: `AuthService` - Lógica de negocio de autenticación
- **Service**: `JwtService` - Generación y validación de tokens JWT
- **Repository**: `UserRepository` - Acceso a datos de usuarios en MongoDB
- **Config**: `SecurityConfig` - Configuración de seguridad
- **Config**: `JwtProperties` - Propiedades de JWT

## Seguridad

- Autenticación basada en JWT
- Tokens de acceso y refresh
- Validación de tokens en cada solicitud
- Integración con Spring Security

## Monitoreo

Incluye Spring Boot Actuator para métricas y health checks.

## Desarrollo

Para desarrollo local:
1. Asegúrate de tener MongoDB corriendo
2. Configura las propiedades de JWT en el Config Server o localmente
3. Ejecuta `mvn spring-boot:run`

## Pruebas

```bash
mvn test
```

Nota: Las pruebas están deshabilitadas por defecto en el pom.xml.
