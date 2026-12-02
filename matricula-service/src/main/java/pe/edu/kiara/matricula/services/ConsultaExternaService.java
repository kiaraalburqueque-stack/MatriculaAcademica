package pe.edu.kiara.matricula.services;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pe.edu.kiara.matricula.clients.CursoClient;
import pe.edu.kiara.matricula.clients.EstudianteClient;
import pe.edu.kiara.matricula.dto.CursoResumen;
import pe.edu.kiara.matricula.dto.EstudianteResumen;
import pe.edu.kiara.matricula.exception.RecursoNoEncontradoException;

/**
 * Comunicación con los otros microservicios protegida con Circuit Breaker. Si el servicio remoto
 * falla o el circuito está abierto, se ejecuta el método fallback y la operación continúa con
 * datos parciales en lugar de fallar por completo.
 */
@Service
public class ConsultaExternaService {
  private static final Logger log = LoggerFactory.getLogger(ConsultaExternaService.class);

  private final EstudianteClient estudianteClient;
  private final CursoClient cursoClient;

  public ConsultaExternaService(EstudianteClient estudianteClient, CursoClient cursoClient) {
    this.estudianteClient = estudianteClient;
    this.cursoClient = cursoClient;
  }

  @CircuitBreaker(name = "estudianteService", fallbackMethod = "estudianteFallback")
  public EstudianteResumen estudiante(Long id) {
    return EstudianteResumen.de(estudianteClient.obtener(id));
  }

  @CircuitBreaker(name = "cursoService", fallbackMethod = "cursoFallback")
  public CursoResumen curso(Long id) {
    return CursoResumen.de(cursoClient.obtener(id));
  }

  private EstudianteResumen estudianteFallback(Long id, Throwable ex) {
    noEncontrado(ex, "Estudiante", id);
    log.warn("Fallback estudianteService para id {}: {}", id, ex.toString());
    return EstudianteResumen.noDisponible(id);
  }

  private CursoResumen cursoFallback(Long id, Throwable ex) {
    noEncontrado(ex, "Curso", id);
    log.warn("Fallback cursoService para id {}: {}", id, ex.toString());
    return CursoResumen.noDisponible(id);
  }

  /** Un 404 significa que el registro no existe: no es una caída, así que no se oculta. */
  private void noEncontrado(Throwable ex, String tipo, Long id) {
    if (ex instanceof FeignException.NotFound) {
      throw new RecursoNoEncontradoException(tipo + " no encontrado: " + id);
    }
  }
}
