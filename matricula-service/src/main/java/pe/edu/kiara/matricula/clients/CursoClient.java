package pe.edu.kiara.matricula.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pe.edu.kiara.matricula.dto.CursoDto;

/** Cliente declarativo: "curso-service" es el nombre registrado en Eureka, no una URL. */
@FeignClient(name = "curso-service", path = "/api/cursos")
public interface CursoClient {
  @GetMapping("/{id}")
  CursoDto obtener(@PathVariable("id") Long id);
}
