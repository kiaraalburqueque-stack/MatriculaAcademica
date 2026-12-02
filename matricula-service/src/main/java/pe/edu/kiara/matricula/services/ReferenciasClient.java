package pe.edu.kiara.matricula.services;

import feign.FeignException;
import org.springframework.stereotype.Component;
import pe.edu.kiara.matricula.clients.CursoClient;
import pe.edu.kiara.matricula.clients.EstudianteClient;
import pe.edu.kiara.matricula.exception.RecursoNoEncontradoException;
import pe.edu.kiara.matricula.exception.ServicioNoDisponibleException;

/**
 * Verifica con OpenFeign que el estudiante y el curso existan antes de registrar una matrícula. Al
 * escribir datos no se usa fallback: sin poder verificar no se guarda (HTTP 503).
 */
@Component
public class ReferenciasClient {
  private final EstudianteClient estudianteClient;
  private final CursoClient cursoClient;

  public ReferenciasClient(EstudianteClient estudianteClient, CursoClient cursoClient) {
    this.estudianteClient = estudianteClient;
    this.cursoClient = cursoClient;
  }

  public void validar(Long estudiante, Long curso) {
    try {
      estudianteClient.obtener(estudiante);
    } catch (FeignException.NotFound ex) {
      throw new RecursoNoEncontradoException("Estudiante no encontrado: " + estudiante);
    } catch (FeignException ex) {
      throw new ServicioNoDisponibleException(
          "No se pudo verificar el estudiante: estudiante-service no disponible");
    }
    try {
      cursoClient.obtener(curso);
    } catch (FeignException.NotFound ex) {
      throw new RecursoNoEncontradoException("Curso no encontrado: " + curso);
    } catch (FeignException ex) {
      throw new ServicioNoDisponibleException(
          "No se pudo verificar el curso: curso-service no disponible");
    }
  }
}
