# Despliegue

## Opción 1: Docker Compose (local o en una VM)

Requiere Docker Desktop.

```bash
docker compose up --build
```

- Gateway: `http://localhost:8080/api/estudiantes`
- Eureka: `http://localhost:8761`
- Circuit breakers: `http://localhost:8083/actuator/circuitbreakers`

Para simular la caída: `docker compose stop curso-service`, y para recuperarlo: `docker compose start curso-service`.

## Opción 2: Railway

Railway permite desplegar varios servicios del mismo repositorio y comunicarlos por su red privada.

1. Crea un proyecto en Railway y agrega un servicio **MySQL**. En su consola ejecuta `database/01_crear_bases_y_tablas.sql`.
2. Agrega cinco servicios desde el repositorio de GitHub (`kiaraalburqueque-stack/MatriculaAcademica`). Todos usan el `Dockerfile` de la raíz; en cada uno define la variable `MODULE` con el nombre del módulo (`eureka-server`, `estudiante-service`, `curso-service`, `matricula-service`, `api-gateway`). Railway pasa las variables del servicio como argumentos de construcción.
3. Variables comunes (servicios con base de datos y gateway):

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` (en eureka-server usa `dev`) |
| `EUREKA_URL` | `http://eureka-server.railway.internal:8761/eureka/` |
| `INSTANCE_HOSTNAME` | `<nombre-del-servicio>.railway.internal` |
| `PORT` | puerto del módulo (8761, 8080, 8081, 8082, 8083) |
| `JAVA_TOOL_OPTIONS` | `-Djava.net.preferIPv6Addresses=true` |

4. En los tres servicios con base de datos: `DB_URL` (`jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/bd_estudiante`, cambiando la base), `DB_USER` y `DB_PASSWORD` con las referencias del servicio MySQL.
5. Genera un dominio público **solo para api-gateway** (y, si quieres mostrar el panel, para eureka-server).
6. Prueba `https://<dominio-gateway>/api/estudiantes` y toma la captura 19.

Los nombres `*.railway.internal` dependen del nombre que le pongas a cada servicio en Railway: usa exactamente los nombres de los módulos.
