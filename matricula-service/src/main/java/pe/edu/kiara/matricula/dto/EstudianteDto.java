package pe.edu.kiara.matricula.dto;

/** Datos del estudiante tal como los devuelve estudiante-service. */
public record EstudianteDto(
    Long id, String codigo, String nombres, String apellidos, String correo, String estado) {}
