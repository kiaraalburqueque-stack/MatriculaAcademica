package pe.edu.kiara.matricula.dto;

import java.time.LocalDate;

/** Matrícula con los datos consultados a estudiante-service y curso-service mediante OpenFeign. */
public record MatriculaDetalleResponse(
    Long id,
    LocalDate fecha,
    String estado,
    EstudianteResumen estudiante,
    CursoResumen curso,
    boolean completo) {}
