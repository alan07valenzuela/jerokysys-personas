# JerokySys - Microservicio Personas

Servicio dueño de la gestión de `Student`, `Guardian` e `Instructor`. Usa las entidades, DTOs y clases base del artefacto compartido `commons`; el esquema lo migra `commons` y este servicio solo valida con `ddl-auto=validate`.

## Configuración

Copiar `src/main/resources/config/private.properties.example` como `private.properties` y completar las credenciales de PostgreSQL y el mismo `JWT_SECRET` usado por auth y gateway. El archivo de credenciales no se versiona.

| Variable | Default | Uso |
|---|---:|---|
| `PERSONAS_SERVER_PORT` | `8084` | Puerto HTTP |
| `EUREKA_SERVER_URL` | `http://localhost:8761/eureka/` | Registro Eureka |
| `JWT_SECRET` | valor de configuración local | Firma HS256 compartida con auth |
| `CACHE_ENABLED` | `true` | Activa o desactiva la caché Redis |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | Conexión Redis |
| `REDIS_PASSWORD` | vacío | Contraseña Redis, si aplica |

## Ejecución

Desde la raíz del repositorio:

```powershell
mvn -f pom.xml -pl jerokysys-personas -am test
```

O ejecutar el backend completo con `./run-backend.ps1`. El servicio se registra como `personas` en Eureka. Swagger directo está en `http://localhost:8084/swagger-ui.html`; desde el gateway, la especificación aparece en `/docs/personas`. Redis es opcional; usa `./run-backend.ps1 -NoCache` para desactivar la caché.

## API

Las rutas base son `/students`, `/guardians` e `/instructors`. Cada recurso tiene CRUD, listado `/all` y listado paginado en su ruta base. Por el gateway se accede bajo `/api/v1`, por ejemplo:

- `POST /api/v1/students` — crea estudiante (`firstName`, `lastName`, `birthDate`; `guardianId` opcional).
- `GET /api/v1/students/search?q=...` — busca por nombre, apellido o RUC.
- `GET /api/v1/guardians/search?q=...` — busca tutores por nombre, apellido o RUC.
- `GET /api/v1/students/{id}` — obtiene estudiante.
- `PUT /api/v1/students/{id}` — actualiza estudiante; `guardianId: null` quita el tutor.
- `PATCH /api/v1/students/{id}` — actualiza solo los campos enviados; `guardianId: null` quita el tutor.
- `GET /api/v1/students/by-guardian/{guardianId}` — lista estudiantes de un tutor.
- `DELETE /api/v1/students/{id}` — borrado lógico.
- Tutores e instructores usan el mismo CRUD y `PATCH /{id}` bajo `/api/v1/guardians` y `/api/v1/instructors`.

En `PATCH`, los campos omitidos conservan su valor. Enviar `null` limpia los campos opcionales (`phone`, `email`, `ruc`, `address`, `relationship` y `guardianId`); `firstName`, `lastName` y `birthDate` no aceptan `null`. Un objeto vacío se rechaza.

Todos los endpoints de negocio requieren JWT y rol `ADMIN` o `SECRETARY`. Los borrados son lógicos, según `AbstractBaseService`. Las relaciones con estudiantes y clases no se serializan como colecciones: se exponen las referencias necesarias y sus asociaciones se administran desde sus respectivos servicios.

## OpenAPI y caché

`src/main/resources/openapi.yaml` es una referencia estática y no genera el contrato servido. SpringDoc genera `/v3/api-docs` desde los controllers; `OpenApiConfig` define el servidor público `/api/v1` y la autenticación Bearer.

Redis guarda DTOs por ID bajo `personas:<dominio>:<id>`. Los dominios `student`, `guardian` e `instructor` tienen TTL de 30 segundos. Las lecturas por ID se cachean; `/all` almacena cada elemento individualmente; crear, actualizar y eliminar invalidan las entradas del dominio. Si Redis falla, las operaciones continúan contra PostgreSQL.
