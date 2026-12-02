package pe.edu.kiara.matricula;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.kiara.matricula.clients.CursoClient;
import pe.edu.kiara.matricula.clients.EstudianteClient;
import pe.edu.kiara.matricula.dto.CursoDto;
import pe.edu.kiara.matricula.dto.EstudianteDto;
import pe.edu.kiara.matricula.model.Matricula;
import pe.edu.kiara.matricula.repository.MatriculaRepository;

/** Verifica la consulta entre microservicios y la respuesta alternativa del Circuit Breaker. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MatriculaDetalleTest {
  @Autowired MockMvc mvc;
  @Autowired MatriculaRepository repository;
  @MockitoBean EstudianteClient estudianteClient;
  @MockitoBean CursoClient cursoClient;

  private Long crearMatricula() {
    var m = new Matricula();
    m.setIdEstudiante(1L);
    m.setIdCurso(2L);
    m.setFecha(LocalDate.of(2026, 12, 2));
    m.setEstado("ACTIVA");
    return repository.saveAndFlush(m).getId();
  }

  @Test
  void detalleConServiciosDisponibles() throws Exception {
    Long id = crearMatricula();
    when(estudianteClient.obtener(1L))
        .thenReturn(new EstudianteDto(1L, "EST001", "Kiara", "Alburqueque", "k@x.com", "ACTIVO"));
    when(cursoClient.obtener(2L)).thenReturn(new CursoDto(2L, "CUR001", "Web", 4, 30));

    mvc.perform(get("/api/matriculas/" + id + "/detalle"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completo").value(true))
        .andExpect(jsonPath("$.estudiante.nombres").value("Kiara"))
        .andExpect(jsonPath("$.curso.nombre").value("Web"));
  }

  @Test
  void detalleUsaFallbackSiCursoCae() throws Exception {
    Long id = crearMatricula();
    when(estudianteClient.obtener(1L))
        .thenReturn(new EstudianteDto(1L, "EST001", "Kiara", "Alburqueque", "k@x.com", "ACTIVO"));
    when(cursoClient.obtener(2L)).thenThrow(new RuntimeException("Connection refused"));

    mvc.perform(get("/api/matriculas/" + id + "/detalle"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completo").value(false))
        .andExpect(jsonPath("$.estudiante.disponible").value(true))
        .andExpect(jsonPath("$.curso.disponible").value(false))
        .andExpect(jsonPath("$.curso.id").value(2));
  }
}
