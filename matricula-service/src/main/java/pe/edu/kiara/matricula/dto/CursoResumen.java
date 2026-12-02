package pe.edu.kiara.matricula.dto;

/** Curso dentro del detalle. Si disponible es false, los datos vienen del fallback. */
public record CursoResumen(
    Long id,
    String codigo,
    String nombre,
    Integer creditos,
    boolean disponible,
    String mensaje) {

  public static CursoResumen de(CursoDto c) {
    return new CursoResumen(c.id(), c.codigo(), c.nombre(), c.creditos(), true, "OK");
  }

  public static CursoResumen noDisponible(Long id) {
    return new CursoResumen(
        id,
        null,
        null,
        null,
        false,
        "curso-service no disponible. Respuesta alternativa (fallback) de Resilience4j");
  }
}
