package pe.edu.kiara.matricula.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pe.edu.kiara.matricula.dto.EstudianteDto;

/** Cliente declarativo: "estudiante-service" es el nombre registrado en Eureka, no una URL. */
@FeignClient(name = "estudiante-service", path = "/api/estudiantes")
public interface EstudianteClient {
  @GetMapping("/{id}")
  EstudianteDto obtener(@PathVariable("id") Long id);
}
