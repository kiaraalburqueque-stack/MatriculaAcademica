# Arquitectura de matrícula académica (Evaluación 04)

```mermaid
flowchart TB
    P[Postman / cliente] -->|:8080| G[API Gateway]
    G -->|lb://estudiante-service| E[Estudiante :8081]
    G -->|lb://curso-service| C[Curso :8082]
    G -->|lb://matricula-service| M[Matrícula :8083]
    M -->|OpenFeign + Circuit Breaker| E
    M -->|OpenFeign + Circuit Breaker| C
    E -.registro.-> K[(Eureka Server :8761)]
    C -.registro.-> K
    M -.registro.-> K
    G -.consulta registro.-> K
    E -->|JPA| DE[(bd_estudiante)]
    C -->|JPA| DC[(bd_curso)]
    M -->|JPA| DM[(bd_matricula)]
```

1. **Eureka Server** mantiene la lista de instancias activas. Cada servicio se registra al arrancar con su `spring.application.name` y envía un latido cada 5 s.
2. **API Gateway** es la única entrada para el cliente. Resuelve `lb://<nombre>` consultando Eureka, así que el cliente no conoce los puertos 8081–8083.
3. **Matrícula** consulta a Estudiante y Curso con **OpenFeign** usando los mismos nombres de Eureka.
4. **Resilience4j** protege esas llamadas: si Curso o Estudiante caen, el **fallback** devuelve una respuesta parcial (`disponible: false`) y, tras varias fallas, el circuito se **abre** para no seguir esperando al servicio caído.
5. Cada servicio tiene **su propia base de datos**; no se comparten tablas ni claves foráneas entre bases.

Estados del Circuit Breaker:

```mermaid
stateDiagram-v2
    [*] --> CLOSED
    CLOSED --> OPEN: ≥50 % de fallos (mín. 3 llamadas)
    OPEN --> HALF_OPEN: después de 10 s
    HALF_OPEN --> CLOSED: 2 llamadas de prueba exitosas
    HALF_OPEN --> OPEN: las llamadas de prueba fallan
```
