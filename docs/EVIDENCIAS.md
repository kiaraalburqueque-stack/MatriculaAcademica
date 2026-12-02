# Capturas para la Evaluación 04

Estudiante: Kiara Paola Alburqueque Arzapalo. Toma capturas reales de tu ejecución y guárdalas en `docs/evidencias/` con el número indicado.

| N.º | Parte | Acción | Qué debe verse |
|---|---|---|---|
| 01 | A | IntelliJ con los 5 módulos ejecutándose | Consolas con puertos 8761, 8080, 8081, 8082, 8083 |
| 02 | A | phpMyAdmin | `bd_estudiante`, `bd_curso`, `bd_matricula` y sus tablas |
| 03 | B | Abrir `http://localhost:8761` | Panel de Eureka con ESTUDIANTE-SERVICE, CURSO-SERVICE, MATRICULA-SERVICE y API-GATEWAY en UP |
| 04 | C | Postman: `GET {{gateway}}/actuator/gateway/routes` | Las tres rutas `lb://` |
| 05 | C | Postman: crear estudiante por `:8080` | URL con puerto 8080, cuerpo, 201 |
| 06 | C | Postman: crear curso por `:8080` | 201 |
| 07 | C | Postman: crear matrícula por `:8080` | 201 |
| 08 | C | Postman: listar, buscar, actualizar por `:8080` | 200 |
| 09 | C | Postman: eliminar por `:8080` | 204 |
| 10 | A | Errores 400 / 404 / 409 por `:8080` | Cuerpo de error JSON |
| 11 | D | `GET {{gateway}}/api/matriculas/{id}/detalle` | `completo: true` con nombre del estudiante y del curso |
| 12 | E | `GET http://localhost:8083/actuator/circuitbreakers` con todo activo | `cursoService` en CLOSED |
| 13 | E | Detener curso-service y repetir el detalle | 200, `curso.disponible: false` y mensaje de fallback |
| 14 | E | Estado del circuito tras varias fallas | `cursoService` en OPEN |
| 15 | E | Consola de matrícula-service | Mensajes `Fallback cursoService ...` |
| 16 | E | Crear matrícula con curso-service detenido | 503 con mensaje controlado |
| 17 | E | Reiniciar curso-service, esperar 10 s, repetir detalle | `completo: true` otra vez (circuito CLOSED) |
| 18 | — | Collection Runner, carpetas 1–3 | Resumen de pruebas aprobadas |
| 19 | 5 | Servicio desplegado | URL pública respondiendo (ver `DESPLIEGUE.md`) |

No muestres contraseñas ni variables con credenciales en las capturas.
