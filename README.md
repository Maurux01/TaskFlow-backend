# TaskFlow API

API REST de **TaskFlow** construida con Spring Boot y PostgreSQL. Incluye autenticación JWT y gestión por usuario de tareas, eventos, alarmas, temporizador y ajustes.

> **Alcance actual:** este repositorio contiene el backend. El frontend está en el proyecto separado [Maurux01/TaskFlow](https://github.com/Maurux01/TaskFlow); su integración desde el navegador debe configurarse allí.

## Tecnologías

- Java 17
- Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA y Bean Validation
- Spring Security, JWT y BCrypt para autenticar y proteger las rutas
- PostgreSQL para los datos de la aplicación
- Maven Wrapper para compilar y ejecutar
- H2 en memoria para las pruebas automatizadas

## Requisitos

- JDK 17 o superior instalado.
- Acceso a PostgreSQL y credenciales configuradas para TaskFlow.

## Configuración y ejecución

### Configurar la conexión

La conexión predeterminada usa PostgreSQL en Neon. Configura `DB_PASSWORD` y genera un secreto JWT aleatorio de al menos 32 bytes en PowerShell antes de iniciar el backend:

```powershell
$env:DB_PASSWORD = 'tu-contraseña'
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$jwtBytes = New-Object byte[] 32
$rng.GetBytes($jwtBytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
.\mvnw.cmd 'spring-boot:run'
```

El host predeterminado es `ep-young-smoke-bez039l6-pooler.c-9.us-east-2.aws.neon.tech`, el puerto `5432`, la base `neondb` y el usuario `neondb_owner`. Si necesitas sobrescribir la conexión, usa `DB_URL` y `DB_USERNAME`. En Render configura `DB_PASSWORD` y `JWT_SECRET` como variables de entorno; no guardes secretos en el repositorio.

La API estará disponible en `http://localhost:8080`; en Render usa el puerto `PORT` que proporciona la plataforma. Hibernate valida el esquema al iniciar (`spring.jpa.hibernate.ddl-auto=validate`) y no crea, modifica ni elimina tablas. Los tokens JWT expiran en 24 horas por defecto; puedes cambiarlo con `JWT_EXPIRATION_MS`.

### Variables de entorno para Render

| Variable | Requerida | Uso |
| --- | --- | --- |
| `JWT_SECRET` | Sí | Secreto de firma JWT de al menos 32 bytes. Puede ser texto UTF-8 o Base64; no reutilices la contraseña de PostgreSQL. |
| `DB_PASSWORD` | Sí | Contraseña del usuario PostgreSQL. |
| `DB_URL` | No | URL JDBC; por defecto apunta a la base Neon indicada arriba. |
| `DB_USERNAME` | No | Usuario PostgreSQL; por defecto `neondb_owner`. |
| `PORT` | No (Render la proporciona) | Puerto HTTP; por defecto `8080` fuera de Render. |
| `JWT_EXPIRATION_MS` | No | Duración del token en milisegundos; por defecto `86400000` (24 horas). |
| `CORS_ALLOWED_ORIGINS` | No | Orígenes frontend separados por comas; por defecto `*`. En producción, configúralo al dominio del frontend. |
| `TRASH_RETENTION_DAYS` | No | Retención de eventos en papelera; por defecto `30` días. |

Genera un valor aleatorio para `JWT_SECRET` localmente y guárdalo directamente en las variables de entorno de Render. No pongas la contraseña en `DB_URL`: JDBC recibe usuario y contraseña por separado mediante `DB_USERNAME` y `DB_PASSWORD`.

### Usar PostgreSQL local (guía Sprint 4)

Si vas a trabajar con PostgreSQL local, crea primero la base `tasks_db` desde pgAdmin o ejecuta `CREATE DATABASE tasks_db;` conectado al servidor. Conserva `application.properties` y sobrescribe la conexión solo en la ventana de PowerShell donde iniciarás la aplicación:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/tasks_db'
$env:DB_USERNAME = 'postgres'
$env:DB_PASSWORD = 'tu-contraseña-local'
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$jwtBytes = New-Object byte[] 32
$rng.GetBytes($jwtBytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
.\mvnw.cmd 'spring-boot:run'
```

Hibernate valida el esquema existente al arrancar y no cambia la base de datos. Asegúrate de que la base y sus tablas ya existan antes de iniciar la aplicación. Reemplaza el usuario y la contraseña de ejemplo por las credenciales de tu PostgreSQL local. Define también `JWT_SECRET` como se muestra en el apartado anterior.

## API

Todos los datos se envían y reciben en JSON. Registro y login son públicos; el resto de rutas requieren `Authorization: Bearer <token>`. Cada usuario solo puede consultar y modificar sus propios recursos.

| Método | Ruta | Descripción | Respuesta de éxito |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Registra una cuenta y devuelve un JWT. | `201 Created` |
| `POST` | `/api/auth/login` | Inicia sesión y devuelve un JWT. | `200 OK` |
| `GET` | `/api/users/me` | Devuelve el perfil de la cuenta autenticada. | `200 OK` |
| `GET`, `POST` | `/api/tasks` | Lista o crea tareas. | `200 OK`, `201 Created` |
| `PUT`, `DELETE` | `/api/tasks/{id}` | Actualiza parcialmente o elimina una tarea propia. | `200 OK`, `204 No Content` |
| `GET`, `POST` | `/api/events` | Lista eventos activos o crea un evento. | `200 OK`, `201 Created` |
| `PUT`, `DELETE` | `/api/events/{id}` | Actualiza o mueve un evento a la papelera. | `200 OK`, `204 No Content` |
| `GET`, `DELETE` | `/api/events/trash` | Lista la papelera o la vacía. | `200 OK`, `204 No Content` |
| `PUT` | `/api/events/{id}/restore` | Restaura un evento de la papelera. | `200 OK` |
| `GET`, `POST` | `/api/alarms` | Lista o crea alarmas. | `200 OK`, `201 Created` |
| `PUT`, `DELETE` | `/api/alarms/{id}` | Actualiza o elimina una alarma propia. | `200 OK`, `204 No Content` |
| `GET`, `POST` | `/api/timer` | Consulta o inicia el temporizador. | `200 OK`, `201 Created` |
| `POST` | `/api/timer/pause`, `/resume`, `/reset` | Pausa, reanuda o reinicia el temporizador. | `200 OK` |
| `GET`, `PUT` | `/api/settings` | Consulta o actualiza ajustes de la cuenta. | `200 OK` |

### Modelo de tarea

| Campo | Tipo | Requerido al crear | Descripción |
| --- | --- | --- | --- |
| `id` | Número | No | Identificador generado por la API. |
| `name` | Texto | Sí | Nombre de la tarea; no puede estar vacío. |
| `description` | Texto | No | Descripción de la tarea. |
| `dueDate` | Fecha (`YYYY-MM-DD`) | Sí | Fecha de entrega, por ejemplo `2026-12-10`. |
| `status` | Texto | Sí | Estado de la tarea, por ejemplo `Pendiente` o `DONE`. |

Los valores de `status` son texto libre; usa los mismos valores en el frontend y el backend.

### Ejemplos de solicitudes (PowerShell)

Primero registra una cuenta (o usa `/api/auth/login`) y guarda el token:

```powershell
$auth = Invoke-RestMethod -Method Post 'http://localhost:8080/api/auth/register' -ContentType 'application/json' -Body (@{ name = 'Ana'; email = 'ana@example.com'; password = 'cambia-esta-clave' } | ConvertTo-Json)
$token = $auth.accessToken
```

Crear una tarea y actualizar solo su estado (sustituye `1` por el identificador real):

```powershell
curl.exe --request POST 'http://localhost:8080/api/tasks' --header 'Content-Type: application/json' --header "Authorization: Bearer $token" --data-raw '{"name":"Preparar entrega","description":"Revisar el proyecto","dueDate":"2026-12-10","status":"Pendiente"}'
curl.exe --request PUT 'http://localhost:8080/api/tasks/1' --header 'Content-Type: application/json' --header "Authorization: Bearer $token" --data-raw '{"status":"DONE"}'
```

Consultar y eliminar:

```powershell
curl.exe 'http://localhost:8080/api/tasks' --header "Authorization: Bearer $token"
curl.exe --request DELETE 'http://localhost:8080/api/tasks/1' --header "Authorization: Bearer $token"
```

Las solicitudes con datos inválidos responden `400 Bad Request`. `PUT` o `DELETE` con un identificador inexistente responden `404 Not Found`.

## CORS y frontend

CORS está configurado globalmente y admite el encabezado `Authorization`. Por defecto permite cualquier origen (`*`) para desarrollo; antes de publicar la API, configura `CORS_ALLOWED_ORIGINS` con el dominio del frontend (se admiten varios separados por comas). El navegador debe enviar el JWT como `Authorization: Bearer <token>` al llamar las rutas protegidas.

## Pruebas

Ejecuta la suite desde PowerShell:

```powershell
.\mvnw.cmd 'test'
```

Las pruebas de integración cubren autenticación, perfil, aislamiento entre usuarios, CRUD de tareas, papelera de eventos, alarmas, temporizador, ajustes y CORS. Usan H2 en memoria, por lo que no necesitan PostgreSQL; para comprobar la conexión real, inicia la aplicación con PostgreSQL configurado.

## Estructura principal

El paquete raíz real es `com.taskflow.taskflow_api` y la clase de inicio se llama `TaskflowApiApplication`:

```text
src/main/java/com/taskflow/taskflow_api/
├── TaskflowApiApplication.java
├── config/
│   ├── SecurityConfig.java          # Reglas de acceso, filtro JWT y BCrypt
│   └── CorsConfig.java              # Acceso del frontend a la API
├── security/
│   ├── JwtService.java               # Creación y validación de tokens
│   ├── JwtAuthFilter.java            # Lectura del token en cada solicitud
│   └── CustomUserDetailsService.java
├── controller/                      # Recepción de solicitudes HTTP
│   ├── AuthController.java           # /api/auth/register y /login
│   ├── UserController.java           # /api/users/me
│   ├── TaskController.java           # /api/tasks
│   ├── EventController.java          # /api/events y papelera
│   ├── AlarmController.java          # /api/alarms
│   ├── TimerController.java          # /api/timer
│   └── SettingsController.java       # /api/settings
├── service/                          # Lógica de negocio
│   ├── AuthService.java
│   ├── TaskService.java
│   ├── EventService.java             # Papelera y restauración de eventos
│   ├── AlarmService.java
│   ├── TimerService.java             # Pausa, reanudación y tiempo restante
│   ├── SettingsService.java
│   └── TrashCleanupService.java      # Limpieza automática de la papelera
├── repository/                      # Acceso a datos con Spring Data JPA
├── model/                            # Entidades persistentes
├── dto/                              # Contratos de entrada y salida
│   ├── auth/                         # LoginRequest, RegisterRequest, AuthResponse y UserResponse
│   ├── task/                         # TaskRequest y TaskResponse
│   ├── event/                        # EventRequest y EventResponse
│   ├── alarm/                        # AlarmRequest y AlarmResponse
│   ├── timer/                        # TimerRequest y TimerResponse
│   └── settings/                     # SettingsRequest y SettingsResponse
└── exception/                        # Manejo de errores HTTP en JSON
    ├── ApiError.java
    ├── EmailAlreadyRegisteredException.java
    ├── ResourceNotFoundException.java
    └── GlobalExceptionHandler.java

src/main/resources/application.properties  # PostgreSQL, JWT, CORS y JPA
src/test/                                  # Pruebas de integración
```