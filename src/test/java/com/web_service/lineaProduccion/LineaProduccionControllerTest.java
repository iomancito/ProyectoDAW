package com.web_service.lineaProduccion;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.web_service.log.LogService;
import com.web_service.nave.Nave;
import com.web_service.nave.NaveService;
import com.web_service.parada.Parada;
import com.web_service.parada.ParadaService;
import com.web_service.security.CustomAuthenticationSuccessHandler;
import com.web_service.security.WebSecurityConfig;

@WebMvcTest(LineaProduccionController.class)
@Import(WebSecurityConfig.class)
@WithMockUser(username = "user", roles = { "USUARIO_LINEA" })

public class LineaProduccionControllerTest {

	@MockitoBean
	private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

	@MockitoBean
	private LineaProduccionService lineaProduccionService;
	@MockitoBean
	private ParadaService paradaService;
	@MockitoBean
	private NaveService naveService;

	@MockitoBean
	private LogService logService;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void listarLineasProduccion() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.nombre("Linea 1").id(1L).nave(n).parada(p).build();
		LineaProduccion lineaProduccion2 = LineaProduccion.builder().nombre("Linea 2").id(2L).parada(p).nave(n)
				.build();

		List<LineaProduccion> lineas = List.of(lineaProduccion, lineaProduccion2);

		when(lineaProduccionService.listarLineasProduccion()).thenReturn(lineas);

		mockMvc.perform(get("/api/linea").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/linea")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(lineaProduccion)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray()) // Verifica que es un array
				.andExpect(jsonPath("$.length()").value(2)) // Verifica que tiene 2 elementos
				.andExpect(jsonPath("$[0].id").value(1)) // Primer elemento
				.andExpect(jsonPath("$[0].nombre").value("Linea 1"))
				.andExpect(jsonPath("$[1].id").value(2)) // Segundo elemento
				.andExpect(jsonPath("$[1].nombre").value("Linea 2"));
	}

	@Test
	void buscarNombreLinea_ok() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.nombre("Linea Especial").id(1L).nave(n).parada(p).build();

		when(lineaProduccionService.buscarLineaProduccionNombre("Especial"))
				.thenReturn(List.of(lineaProduccion));

		mockMvc.perform(get("/api/linea/nombre/Especial")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].nombre").value("Linea Especial"));
	}

	@Test
	void buscarNombreLinea_noEncontrado() throws Exception {
		when(lineaProduccionService.buscarLineaProduccionNombre("Inexistente"))
				.thenReturn(List.of());

		mockMvc.perform(get("/api/linea/nombre/Inexistente")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void buscarNombreLinea_sinParametro() throws Exception {
		mockMvc.perform(get("/api/linea/nombre/") // sin parámetro
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(0));

	}

	@Test
	void buscarNombreNave_ok() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave Especial").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.nombre("Linea 1").id(1L).nave(n).parada(p).build();

		when(lineaProduccionService.buscarLineaProduccionNombreNave("Especial"))
				.thenReturn(List.of(lineaProduccion));

		mockMvc.perform(get("/api/linea/nave/Especial")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].nave.nombre").value("Nave Especial"));
	}

	@Test
	void buscarNombreNave_noEncontrado() throws Exception {
		when(lineaProduccionService.buscarLineaProduccionNombreNave("Inexistente"))
				.thenReturn(List.of());

		mockMvc.perform(get("/api/linea/nave/Inexistente")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void buscarNombreNave_sinParametro() throws Exception {
		mockMvc.perform(get("/api/linea/nave/") // sin parámetro
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(0));

	}

	@Test
	void buscarNombreParada_ok() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada Especial").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.nombre("Linea 1").id(1L).nave(n).parada(p).build();

		when(lineaProduccionService.buscarLineaProduccionNombreParada("Especial"))
				.thenReturn(List.of(lineaProduccion));

		mockMvc.perform(get("/api/linea/parada/Especial")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].parada.nombre").value("Parada Especial"));
	}

	@Test
	void buscarNombreParada_noEncontrado() throws Exception {
		when(lineaProduccionService.buscarLineaProduccionNombreParada("Inexistente"))
				.thenReturn(List.of());

		mockMvc.perform(get("/api/linea/parada/Inexistente")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void buscarNombreParada_sinParametro() throws Exception {
		mockMvc.perform(get("/api/linea/parada/") // sin parámetro
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void nuevaLineaProduccion_sinAuth() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.nombre("Linea 1").nave(n).parada(p).build();

		try {
			mockMvc.perform(post("/api/linea")
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(lineaProduccion)))
					.andExpect(status().isForbidden());
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	@Test
	void nuevaLineaProduccion_conAuth() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.nombre("Linea 1").nave(n).parada(p).build();

		when(lineaProduccionService.nuevaLineaProduccion(lineaProduccion))
				.thenReturn(LineaProduccion.builder().id(1L).nombre("Linea 1").nave(n).parada(p).build());

		mockMvc.perform(post("/api/linea")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("admin").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(lineaProduccion)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.nombre").value("Linea 1"));
	}

	@Test
	void nuevaLineaProduccion_conAuth_datosInvalidos() throws Exception {
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.nombre("") // nombre inválido
				.build();

		mockMvc.perform(post("/api/linea")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("admin").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(lineaProduccion)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void nuevaLineaProduccion_conAuth_integrityViolation() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.nombre("Linea 1").nave(n).parada(p).build();

		when(lineaProduccionService.nuevaLineaProduccion(lineaProduccion))
				.thenThrow(new org.springframework.dao.DataIntegrityViolationException("Duplicate entry"));

		mockMvc.perform(post("/api/linea")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("admin").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(lineaProduccion)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Elemento duplicado."));
	}

	@Test
	void eliminarLineaProduccion_sinAuth() throws Exception {
		try {
			mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/linea/1")
					.contentType(MediaType.APPLICATION_JSON))
					.andExpect(status().isForbidden());
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	@Test
	void eliminarLineaProduccion_conAuth() throws Exception {
		when(lineaProduccionService.eliminarLineaProduccion(1L)).thenReturn(true);
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/linea/1")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("admin").roles("ADMINISTRADOR")))
				.andExpect(status().isOk());
	}

	@Test
	void eliminarLineaProduccion_conAuth_noEncontrado() throws Exception {
		when(lineaProduccionService.eliminarLineaProduccion(1L)).thenReturn(false);
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/linea/1")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("admin").roles("ADMINISTRADOR")))
				.andExpect(status().isNotFound());
	}

	@Test
	void modificarLineaProduccion_sinAuth() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.id(1L)
				.nombre("Linea Modificada").nave(n).parada(p).build();
		try {
			mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/linea")
					.contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(lineaProduccion)))
					.andExpect(status().isForbidden());
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	@Test
	void modificarLineaProduccion_conAuth() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.id(1L)
				.nombre("Linea Modificada").nave(n).parada(p).build();
		when(lineaProduccionService.modificarLineaProduccion(lineaProduccion))
				.thenReturn(Optional.of(lineaProduccion));
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/linea")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("admin").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(lineaProduccion)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.nombre").value("Linea Modificada"));
	}

	@Test
	void modificarLineaProduccion_conAuth_noEncontrado() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.id(1L)
				.nombre("Linea Modificada").nave(n).parada(p).build();
		when(lineaProduccionService.modificarLineaProduccion(lineaProduccion))
				.thenReturn(Optional.empty());
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/linea")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("admin").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(lineaProduccion)))
				.andExpect(status().isNotFound());
	}

	@Test
	void modificarLineaProduccion_conAuth_datosInvalidos() throws Exception {
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.id(1L)
				.nombre("") // nombre inválido
				.build();

		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/linea")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("admin").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(lineaProduccion)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void modificarLineaProduccion_conAuth_integrityViolation() throws Exception {
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		Nave n = Nave.builder().id(1L).nombre("Nave 1").build();
		LineaProduccion lineaProduccion = LineaProduccion.builder()
				.id(1L)
				.nombre("Linea Modificada").nave(n).parada(p).build();
		when(lineaProduccionService.modificarLineaProduccion(lineaProduccion))
				.thenThrow(new org.springframework.dao.DataIntegrityViolationException("Duplicate entry"));
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/linea")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("admin").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(lineaProduccion)))
				.andExpect(status().isBadRequest());
	}
}
