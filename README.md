# TaskFlow API

API REST para gestionar las tareas de **TaskFlow** con Spring Boot y PostgreSQL. Expone operaciones para consultar, crear, actualizar y eliminar tareas, y está preparada para que el frontend de TaskFlow consuma sus endpoints mediante HTTP y JSON.

> **Alcance actual:** este repositorio contiene el backend. El frontend está en el proyecto separado [Maurux01/TaskFlow](https://github.com/Maurux01/TaskFlow); su integración desde el navegador debe configurarse allí.

## Tecnologías

- Java 17
- Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA y Bean Validation
- PostgreSQL para los datos de la aplicación
- Maven Wrapper para compilar y ejecutar
- H2 en memoria para las pruebas automatizadas

## Requisitos

- JDK 17 o superior instalado.
- PostgreSQL en ejecución.
- Una base de datos llamada `tasks_db`.

## Configuración y ejecución

### 1. Crear la base de datos

Crea `tasks_db` desde pgAdmin o ejecuta esta sentencia conectado a PostgreSQL:

```sql
CREATE DATABASE tasks_db;
```

No ejecutes la sentencia si la base ya existe.

### 2. Configurar la conexión

La aplicación lee la conexión desde `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. En PowerShell, configura las variables y arranca el backend desde la raíz del proyecto:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/tasks_db'
$env:DB_USERNAME = 'postgres'
$env:DB_PASSWORD = 'tu-contraseña'
.\mvnw.cmd 'spring-boot:run'
```

Reemplaza el usuario y la contraseña de ejemplo por las credenciales de tu instalación. Si no defines las variables, la configuración local usa `jdbc:postgresql://localhost:5432/tasks_db` y las credenciales `postgres` / `postgres`. No uses esos valores predeterminados en un entorno publicado ni guardes contraseñas reales en el repositorio.

La API estará disponible en `http://localhost:8080`. Hibernate crea o actualiza la tabla `tasks` al iniciar (`spring.jpa.hibernate.ddl-auto=update`).

## API

Todas las rutas usan el prefijo `/api/tasks`. Los datos se envían y reciben en JSON.

| Método | Ruta | Descripción | Respuesta de éxito |
| --- | --- | --- | --- |
| `GET` | `/api/tasks` | Devuelve la lista de tareas. | `200 OK` |
| `POST` | `/api/tasks` | Crea una tarea. | `201 Created` |
| `PUT` | `/api/tasks/{id}` | Actualiza los campos enviados de una tarea. | `200 OK` |
| `DELETE` | `/api/tasks/{id}` | Elimina una tarea. | `204 No Content` |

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

Crear una tarea:

```powershell
curl.exe --request POST 'http://localhost:8080/api/tasks' --header 'Content-Type: application/json' --data-raw '{"name":"Preparar entrega","description":"Revisar el proyecto","dueDate":"2026-12-10","status":"Pendiente"}'
```

Actualizar solo el estado (sustituye `1` por el identificador real):

```powershell
curl.exe --request PUT 'http://localhost:8080/api/tasks/1' --header 'Content-Type: application/json' --data-raw '{"status":"DONE"}'
```

Consultar y eliminar:

```powershell
curl.exe 'http://localhost:8080/api/tasks'
curl.exe --request DELETE 'http://localhost:8080/api/tasks/1'
```

Las solicitudes con datos inválidos responden `400 Bad Request`. `PUT` o `DELETE` con un identificador inexistente responden `404 Not Found`.

## CORS y frontend

CORS está habilitado en el controlador para permitir solicitudes desde el frontend durante el desarrollo. La configuración actual permite cualquier origen (`*`); antes de publicar la API, restringe el origen al dominio que aloje el frontend. Para desarrollo, el navegador puede llamar directamente a `http://localhost:8080/api/tasks`.

## Pruebas

Ejecuta la suite desde PowerShell:

```powershell
.\mvnw.cmd 'test'
```

Las pruebas de integración cubren el CRUD, las validaciones, los identificadores inexistentes y CORS. Usan H2 en memoria, por lo que no necesitan PostgreSQL; para comprobar la conexión real, inicia la aplicación con PostgreSQL configurado.

## Estructura principal

```text
src/main/java/com/taskflow/taskflow_api/
├── controller/   # Endpoints REST de tareas
├── model/        # Entidad Task y validaciones
└── repository/   # Acceso a datos con Spring Data JPA
src/main/resources/application.properties  # Configuración de PostgreSQL y JPA
src/test/                                  # Pruebas de integración
```