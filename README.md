# Sistema de matrícula académica con microservicios

Evaluación 04 · Desarrollo de aplicaciones Web Avanzado · Laboratorio 2: Matrícula académica

**Estudiante:** Kiara Paola Alburqueque Arzapalo

**Sección:** completar antes de entregar.

Tres microservicios Spring Boot (Estudiante, Curso y Matrícula), cada uno con su propia base MySQL, integrados con:

- **Eureka Server** para registro y descubrimiento de servicios.
- **Spring Cloud Gateway** como punto de entrada único (puerto 8080).
- **OpenFeign** para que Matrícula consulte a Estudiante y Curso por su nombre en Eureka.
- **Resilience4j (Circuit Breaker + Fallback)** para que la caída de un servicio no interrumpa la consulta.

## Módulos y puertos

| Módulo | Clase principal | Puerto | Base de datos | Función |
|---|---|---|---|---|
| eureka-server | EurekaServerApplication | 8761 | — | Registro de servicios (panel web) |
| api-gateway | ApiGatewayApplication | 8080 | — | Entrada única: `/api/estudiantes`, `/api/cursos`, `/api/matriculas` |
| estudiante-service | EstudianteApplication | 8081 | bd_estudiante | CRUD de estudiantes |
| curso-service | CursoApplication | 8082 | bd_curso | CRUD de cursos |
| matricula-service | MatriculaApplication | 8083 | bd_matricula | CRUD de matrículas + OpenFeign + Resilience4j |

Versiones: Spring Boot 3.5.14, Spring Cloud 2025.0.0, Resilience4j 2.3.0, Java 17 o superior.

## Requisitos

- JDK 17 o superior (se recomienda 21).
- IntelliJ IDEA con soporte Maven (o el Maven Wrapper incluido).
- XAMPP con MySQL iniciado.
- Postman.
- Internet la primera vez para descargar dependencias.

## 1. Preparar MySQL (XAMPP)

1. Inicia **MySQL** y **Apache** en XAMPP Control Panel.
2. Abre `http://localhost/phpmyadmin` → **Importar** → `database/01_crear_bases_y_tablas.sql` → **Continuar**.
3. Comprueba que existan `bd_estudiante`, `bd_curso` y `bd_matricula` con sus tablas.
4. El perfil `dev` usa `root` sin contraseña. Si tu MySQL tiene otra, define `DB_USER` y `DB_PASSWORD` en la configuración de ejecución de cada servicio.

Hibernate usa `ddl-auto: validate`: comprueba el esquema, no crea tablas.

## 2. Ejecutar en IntelliJ

1. **File → Open** y selecciona la carpeta que contiene el `pom.xml` principal. Ábrelo como proyecto Maven y espera a que descargue las dependencias (**Reload All Maven Projects** si hace falta).
2. Inicia las aplicaciones **en este orden** (ya hay configuraciones en `.run`):
   1. `Eureka - 8761` → abre `http://localhost:8761` y verás el panel.
   2. `Estudiante - 8081`, `Curso - 8082`, `Matricula - 8083`.
   3. `Gateway - 8080`.
3. Espera unos 10–30 segundos: en el panel de Eureka deben aparecer **ESTUDIANTE-SERVICE, CURSO-SERVICE, MATRICULA-SERVICE y API-GATEWAY** con estado UP.
4. Prueba por el Gateway: `http://localhost:8080/api/estudiantes`, `http://localhost:8080/api/cursos`, `http://localhost:8080/api/matriculas`.

### Alternativa desde PowerShell

```powershell
.\mvnw.cmd clean verify
java -jar eureka-server/target/eureka-server-1.0.0.jar
java -jar estudiante-service/target/estudiante-service-1.0.0.jar
java -jar curso-service/target/curso-service-1.0.0.jar
java -jar matricula-service/target/matricula-service-1.0.0.jar
java -jar api-gateway/target/api-gateway-1.0.0.jar
```

(cada `java -jar` en su propia terminal, en ese orden).

### Alternativa con Docker

```bash
docker compose up --build
```

Levanta MySQL (con el script SQL), Eureka, los tres servicios y el Gateway. Ver `docs/DESPLIEGUE.md`.

## 3. Eureka Server (Parte B)

- Proyecto independiente `eureka-server` con `@EnableEurekaServer`.
- No se registra a sí mismo (`register-with-eureka: false`, `fetch-registry: false`).
- Cada microservicio tiene `spring-cloud-starter-netflix-eureka-client` y se registra automáticamente con su `spring.application.name` en `http://localhost:8761/eureka/` (variable `EUREKA_URL`).
- En `dev`, Eureka elimina en ~15 s las instancias que dejan de enviar latidos, para que la caída de un servicio se note rápido en la demostración.

## 4. API Gateway (Parte C)

`api-gateway/src/main/resources/application.yml`:

| Ruta del Gateway | Destino (nombre en Eureka) |
|---|---|
| `/api/estudiantes/**` | `lb://estudiante-service` |
| `/api/cursos/**` | `lb://curso-service` |
| `/api/matriculas/**` | `lb://matricula-service` |

`lb://` indica que el Gateway busca la instancia en Eureka y balancea la carga; no se escriben puertos internos. Las rutas configuradas se pueden ver en `http://localhost:8080/actuator/gateway/routes`.

## 5. OpenFeign (Parte D)

Operación elegida: **detalle de matrícula**. Una matrícula solo guarda `idEstudiante` e `idCurso`; para mostrar el nombre del estudiante y del curso, Matrícula los consulta a los otros servicios.

- `clients/EstudianteClient` → `@FeignClient(name = "estudiante-service")`
- `clients/CursoClient` → `@FeignClient(name = "curso-service")`
- `@EnableFeignClients` en `MatriculaApplication`.
- Nuevo endpoint: `GET /api/matriculas/{id}/detalle`.
- Al crear o actualizar una matrícula, `ReferenciasClient` también usa Feign para verificar que el estudiante y el curso existan (404 si no existen).

Ejemplo de respuesta (`GET http://localhost:8080/api/matriculas/1/detalle`):

```json
{
  "id": 1,
  "fecha": "2026-12-02",
  "estado": "ACTIVA",
  "estudiante": { "id": 1, "codigo": "EST001", "nombres": "Kiara Paola", "apellidos": "Alburqueque Arzapalo", "correo": "kiara@example.com", "disponible": true, "mensaje": "OK" },
  "curso": { "id": 1, "codigo": "CUR001", "nombre": "Desarrollo de aplicaciones Web", "creditos": 4, "disponible": true, "mensaje": "OK" },
  "completo": true
}
```

## 6. Resilience4j: Circuit Breaker y Fallback (Parte E)

En `matricula-service`, `services/ConsultaExternaService` envuelve cada llamada Feign con `@CircuitBreaker`:

| Instancia | Protege | Fallback |
|---|---|---|
| `estudianteService` | llamada a estudiante-service | `estudianteFallback` |
| `cursoService` | llamada a curso-service | `cursoFallback` |

Configuración (`matricula-service/src/main/resources/application.yml`): ventana de 5 llamadas, mínimo 3, se abre con 50 % de fallos, permanece abierto 10 s y luego pasa a HALF_OPEN con 2 llamadas de prueba. Un 404 (registro inexistente) se ignora: no es una caída del servicio.

**Cómo simularlo:**

1. Con todo funcionando, ejecuta `GET http://localhost:8080/api/matriculas/{id}/detalle` → `completo: true`.
2. Detén `Curso - 8082` en IntelliJ.
3. Repite la solicitud: responde **200** con los datos del estudiante y, en `curso`, `disponible: false` y el mensaje del fallback. La operación no se interrumpe.
4. Tras varias fallas, `http://localhost:8083/actuator/circuitbreakers` muestra `cursoService` en estado **OPEN**: el fallback responde al instante sin intentar llamar al servicio caído.
5. Vuelve a iniciar `Curso - 8082`; después de 10 s el circuito pasa a HALF_OPEN y luego a CLOSED, y el detalle vuelve a ser completo.

Al **registrar** una matrícula no se usa respuesta alternativa: si curso-service está caído no se puede comprobar el curso, así que se responde **503** con un mensaje claro en lugar de guardar datos sin verificar.

## Endpoints (a través del Gateway, puerto 8080)

| Método | Ruta | Resultado |
|---|---|---|
| GET | /api/estudiantes, /api/cursos o /api/matriculas | 200, lista |
| GET | /api/{recurso}/{id} | 200 o 404 |
| POST | /api/{recurso} | 201 y recurso creado |
| PUT | /api/{recurso}/{id} | 200 |
| DELETE | /api/{recurso}/{id} | 204 o 404 |
| GET | /api/matriculas/{id}/detalle | 200 (completo o con fallback) o 404 |

### Ejemplos de cuerpo

`POST http://localhost:8080/api/estudiantes`

```json
{ "codigo": "EST001", "nombres": "Kiara Paola", "apellidos": "Alburqueque Arzapalo", "correo": "kiara@example.com", "estado": "ACTIVO" }
```

`POST http://localhost:8080/api/cursos`

```json
{ "codigo": "CUR001", "nombre": "Desarrollo de aplicaciones Web", "creditos": 4, "vacantes": 30 }
```

`POST http://localhost:8080/api/matriculas`

```json
{ "idEstudiante": 1, "idCurso": 1, "fecha": "2026-12-02", "estado": "ACTIVA" }
```

Usa los IDs reales devueltos al crear el estudiante y el curso.

## Validaciones y errores

- Textos obligatorios con `@NotBlank` y límites de longitud.
- Correo con `@Email` y `@NotBlank`.
- Estudiante: estado `ACTIVO` o `INACTIVO` y código único.
- Curso: créditos enteros mayores que cero, vacantes enteras mayores o iguales a cero y código único.
- Matrícula: IDs positivos, fecha obligatoria y estado `ACTIVA` o `ANULADA`.
- En PUT se requieren todos los campos, igual que en POST.
- 400 para validaciones, fechas, IDs o JSON incorrectos.
- 404 para registros inexistentes o referencias inexistentes al matricular.
- 409 para códigos duplicados o restricciones de integridad.
- 503 si al registrar o actualizar una matrícula no se puede verificar Estudiante o Curso.

Ejemplo de estructura de error (el mensaje de cada campo puede variar según el idioma del validador):

```json
{
  "timestamp": "2026-11-04T15:00:00Z",
  "status": 400,
  "mensaje": "Revise los campos enviados",
  "ruta": "/api/cursos",
  "campos": { "creditos": "must be greater than 0" }
}
```

## Perfiles dev y prod

| Valor | dev (predeterminado) | prod |
|---|---|---|
| Base de datos | `localhost:3306`, base propia de cada servicio | `DB_URL` obligatoria |
| Usuario / contraseña | `DB_USER` o root / `DB_PASSWORD` o vacío | `DB_USER` / `DB_PASSWORD` obligatorios |
| Esquema | validate | validate |
| SQL en consola | activado | desactivado |
| Eureka | `EUREKA_URL` o `http://localhost:8761/eureka/` | `EUREKA_URL` |
| Puerto HTTP | `PORT` o el puerto del servicio | `PORT` o el puerto del servicio |

Activa producción con `SPRING_PROFILES_ACTIVE=prod`. `INSTANCE_HOSTNAME` define con qué nombre se registra cada servicio en Eureka (por defecto `localhost`).

## Pruebas con Postman

1. Inicia todo según el punto 2.
2. Importa `postman/MatriculaAcademica.postman_collection.json`.
3. Ejecuta con **Collection Runner** las carpetas 1 a 3 (Eureka/Gateway, CRUD por el Gateway, OpenFeign). Todas las solicitudes CRUD usan `{{gateway}}` = `http://localhost:8080`.
4. Para la carpeta 5 (Fallback): detén curso-service y ejecuta sus solicitudes una por una.
5. Al final ejecuta la carpeta 4 (limpieza).

Toma las capturas indicadas en `docs/EVIDENCIAS.md`.

Pruebas automáticas: `.\mvnw.cmd test` (H2 en memoria, perfil `test`, Eureka desactivado). `MatriculaDetalleTest` verifica la respuesta normal y el fallback.

## Entregables

| Entregable | Ubicación |
|---|---|
| Código de los tres microservicios | `estudiante-service/`, `curso-service/`, `matricula-service/` |
| Eureka Server | `eureka-server/` |
| API Gateway | `api-gateway/` |
| OpenFeign y Resilience4j | `matricula-service/.../clients/`, `services/ConsultaExternaService.java`, `application.yml` |
| Script SQL | `database/01_crear_bases_y_tablas.sql` |
| Colección Postman | `postman/MatriculaAcademica.postman_collection.json` |
| Arquitectura | `docs/ARQUITECTURA.md` |
| Capturas | `docs/EVIDENCIAS.md` (lista de capturas a tomar) |
| Despliegue | `Dockerfile`, `docker-compose.yml`, `docs/DESPLIEGUE.md` |

## Problemas frecuentes

- **El servicio no aparece en Eureka**: inicia primero `eureka-server`, espera unos segundos y revisa `EUREKA_URL`.
- **503 desde el Gateway justo al arrancar**: el Gateway aún no descargó el registro de Eureka; espera 10–30 s.
- **Access denied for user**: revisa `DB_USER` y `DB_PASSWORD`.
- **Communications link failure**: inicia MySQL en XAMPP.
- **Schema-validation missing table**: importa el script SQL completo.
- **Port already in use**: detén la ejecución anterior.
- **404 al matricular**: usa los IDs reales de las respuestas de creación.
