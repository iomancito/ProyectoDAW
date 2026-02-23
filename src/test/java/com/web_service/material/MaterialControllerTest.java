package com.web_service.material;

import static org.hamcrest.CoreMatchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import com.web_service.security.CustomAuthenticationSuccessHandler;
import com.web_service.security.WebSecurityConfig;

@WebMvcTest(MaterialController.class)
@Import(WebSecurityConfig.class)
@WithMockUser(username = "user", roles = { "USUARIO_LINEA" })
public class MaterialControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private MaterialService materialService;
	@MockitoBean
	private LogService logService;
	@MockitoBean
	private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void nuevoMaterial_unauthorized() throws Exception {
		Material material = new Material();
		material.setId(1L);
		material.setNombre("Madera");
		material.setReferencia("ABC123");

		mockMvc.perform(post("/api/material")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(material)))
				.andExpect(status().isForbidden());
	}

	@Test
	void nuevoMaterial_ok() throws Exception {
		Material material = new Material();
		material.setId(1L);
		material.setNombre("Madera");
		material.setReferencia("ABC123");

		when(materialService.nuevoMaterial(any(Material.class))).thenReturn(material);

		mockMvc.perform(post("/api/material")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("user").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(material)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1L))
				.andExpect(jsonPath("$.nombre").value("Madera"));
	}

	@Test
	void nuevoMaterial_errorValidacion() throws Exception {
		Material material = new Material();
		material.setId(1L);
		material.setNombre("Tornillo");
		material.setReferencia("");

		mockMvc.perform(post("/api/material")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("user").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(material)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.body[0].field").value("referencia"));
	}

	@Test
	void nuevoMaterial_errorDuplicado() throws Exception {
		Material material = new Material();
		material.setId(1L);
		material.setNombre("Tornillo");
		material.setReferencia("ABF123");
		when(materialService.nuevoMaterial(any(Material.class)))
				.thenThrow(new org.springframework.dao.DataIntegrityViolationException("Duplicate entry"));

		mockMvc.perform(post("/api/material")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("user").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(material)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("error").value("Elemento duplicado."));
	}

	@Test
	void modificarMaterial_noAuth() throws Exception {
		Material material = new Material();
		material.setId(1L);
		material.setNombre("");
		material.setReferencia("ABC123");

		mockMvc.perform(put("/api/material")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(material)))
				.andExpect(status().isForbidden());
	}

	@Test
	void modificarMaterial_auth() throws Exception {
		Material material = new Material();
		material.setId(1L);
		material.setNombre("Madera");
		material.setReferencia("ABC123");

		Optional<Material> m1 = Optional.of(material);

		when(materialService.modificarMaterial(any(Material.class))).thenReturn(m1);

		mockMvc.perform(put("/api/material")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("user").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(m1)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Madera"));
	}

	@Test
	void modificarMaterial_noEncontrado() throws Exception {

		Material material = Material.builder().id(1L).nombre("Madera").referencia("ABC123").build();

		when(materialService.modificarMaterial(any(Material.class))).thenReturn(Optional.empty());

		mockMvc.perform(put("/api/material")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("user").roles("ADMINISTRADOR"))
				.content(objectMapper.writeValueAsString(material)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Material no encontrado"));
	}

	@Test
	void eliminarMaterial_noEncontrado() throws Exception {
		when(materialService.eliminarMaterial(1L)).thenReturn(false);
		mockMvc.perform(delete("/api/material/1")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("user").roles("ADMINISTRADOR"))
				.content(""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Material no encontrado"));
	}

	@Test
	void eliminarMaterial_conAuth() throws Exception {
		when(materialService.eliminarMaterial(1L)).thenReturn(true);
		mockMvc.perform(delete("/api/material/1")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("user").roles("ADMINISTRADOR")))
				.andExpect(status().isOk());
	}

	@Test
	void eliminarMaterial_sinAuth() throws Exception {
		mockMvc.perform(delete("/api/material/1")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isForbidden());
	}

	@Test
	void eliminarMaterial_noEncontrado_conAuth() throws Exception {
		when(materialService.eliminarMaterial(1L)).thenReturn(false);
		mockMvc.perform(delete("/api/material/1")
				.contentType(MediaType.APPLICATION_JSON)
				.with(user("user").roles("ADMINISTRADOR"))
				.content(""))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Material no encontrado"));
	}

	@Test
	void listarMateriales() throws Exception {
		Material m1 = Material.builder().id(1L).nombre("Madera").referencia("ABC123").build();
		Material m2 = Material.builder().id(2L).nombre("Tornillo").referencia("ABC321").build();
		List<Material> lista = List.of(m1, m2);
		when(materialService.listarMaterial()).thenReturn(lista);

		mockMvc.perform(get("/api/material"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1L))
				.andExpect(jsonPath("$[1].id").value(2L))
				.andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void listarMaterialesRef() throws Exception {
		Material m1 = Material.builder().id(1L).nombre("Madera").referencia("ABC123").build();

		List<Material> lista = List.of(m1);
		when(materialService.buscarMaterialReferencia(m1.getReferencia())).thenReturn(lista);

		mockMvc.perform(get("/api/material/referencia/ABC123"))
				.andExpect(jsonPath("$[0].referencia").value("ABC123"))
				.andExpect(status().isOk());
	}

	@Test

	void listarMaterialesNombre() throws Exception {
		Material m1 = new Material();
		m1.setId(1L);
		m1.setNombre("Madera");
		m1.setReferencia("ABC123");

		List<Material> lista = List.of(m1);
		when(materialService.buscarMaterialNombre(m1.getNombre())).thenReturn(lista);

		mockMvc.perform(get("/api/material/nombre/Madera"))
				.andExpect(jsonPath("$[0].nombre").value("Madera"))
				.andExpect(status().isOk());
	}

	@Test
	void listarMaterialesDescripcion() throws Exception {
		Material m1 = new Material();
		m1.setId(1L);
		m1.setNombre("Madera");
		m1.setReferencia("ABC123");
		m1.setDescripcion("Madera de pino");

		List<Material> lista = List.of(m1);
		when(materialService.buscarMaterialDescripcion("pino")).thenReturn(lista);

		mockMvc.perform(get("/api/material/descripcion/pino"))
				.andExpect(jsonPath("$[0].descripcion").value(containsString("pino")))
				.andExpect(status().isOk());
	}
}
