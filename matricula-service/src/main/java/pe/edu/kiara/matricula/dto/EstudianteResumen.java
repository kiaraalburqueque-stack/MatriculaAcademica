package pe.edu.kiara.matricula.dto;

/** Estudiante dentro del detalle. Si disponible es false, los datos vienen del fallback. */
public record EstudianteResumen(
    Long id,
    String codigo,
    String nombres,
    String apellidos,
    String correo,
    boolean disponible,
    String mensaje) {

  public static EstudianteResumen de(EstudianteDto e) {
    return new EstudianteResumen(
        e.id(), e.codigo(), e.nombres(), e.apellidos(), e.correo(), true, "OK");
  }

  public static EstudianteResumen noDisponible(Long id) {
    return new EstudianteResumen(
        id,
        null,
        null,
        null,
        null,
        false,
        "estudiante-service no disponible. Respuesta alternativa (fallback) de Resilience4j");
  }
}
