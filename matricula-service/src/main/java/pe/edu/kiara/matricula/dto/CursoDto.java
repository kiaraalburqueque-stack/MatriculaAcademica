package pe.edu.kiara.matricula.dto;

/** Datos del curso tal como los devuelve curso-service. */
public record CursoDto(Long id, String codigo, String nombre, Integer creditos, Integer vacantes) {}
