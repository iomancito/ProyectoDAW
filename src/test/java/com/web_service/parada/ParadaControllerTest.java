package com.web_service.parada;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.web_service.log.LogService;
import com.web_service.security.CustomAuthenticationSuccessHandler;
import com.web_service.security.WebSecurityConfig;

@WebMvcTest(ParadaController.class)
@Import(WebSecurityConfig.class)
@WithMockUser(username = "user", roles = { "USUARIO_LINEA" })
public class ParadaControllerTest {

    @MockitoBean
    private ParadaService paradaService;

    @MockitoBean
    private LogService logService;

    @MockitoBean
    private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listarParadasTest() throws Exception {
        Parada parada1 = Parada.builder().id(1L).nombre("Parada 1").build();
        Parada parada2 = Parada.builder().id(2L).nombre("Parada 2").build();

        when(paradaService.listarParadas()).thenReturn(List.of(parada1, parada2));

        mockMvc.perform(get("/api/parada"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listarParadasVaciasTest() throws Exception {
        when(paradaService.listarParadas()).thenReturn(List.of());

        mockMvc.perform(get("/api/parada"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void nuevaParada_UnauthorizedTest() throws Exception {
        Parada nuevaParada = Parada.builder().nombre("Nueva Parada").build();

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/parada")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(nuevaParada)))
                .andExpect(status().isForbidden());
    }

    @Test
    void nuevaParada_withAdminRole_AuthorizedTest() throws Exception {
        Parada nuevaParada = Parada.builder().nombre("Nueva Parada").build();

        when(paradaService.nuevaParada(nuevaParada))
                .thenReturn(nuevaParada);

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/parada")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(nuevaParada)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Nueva Parada"));
    }

    @Test
    void nuevaParada_withAdminRole_InvalidDataTest() throws Exception {
        Parada nuevaParada = Parada.builder().nombre("").build();

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/parada")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(nuevaParada)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].objectName").value("parada"))
                .andExpect(jsonPath("$[0].defaultMessage").exists());
    }

    @Test
    void nuevaParada_conAuth_integrationViolationTest() throws Exception {
        Parada nuevaParada = Parada.builder().nombre("Parada Duplicada").build();

        when(paradaService.nuevaParada(nuevaParada))
                .thenThrow(new org.springframework.dao.DataIntegrityViolationException("Duplicate entry"));
        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/parada")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(nuevaParada)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Elemento duplicado."));
    }

    @Test
    void eliminarParada_UnauthorizedTest() throws Exception {
        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/parada/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void eliminarParada_withAdminRole_AuthorizedTest() throws Exception {
        when(paradaService.eliminarParada(1L)).thenReturn(true);

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/parada/1")
                        .with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isOk())
                .andExpect(content().string("Elemento parada eliminado."));
    }

    @Test
    void eliminarParada_withAdminRole_NotFoundTest() throws Exception {
        when(paradaService.eliminarParada(1L)).thenReturn(false);

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/parada/1")
                        .with(user("admin").roles("ADMINISTRADOR")))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Elemento no encontrado."));
    }

    @Test
    void modificarParada_UnauthorizedTest() throws Exception {
        Parada paradaModificada = Parada.builder().id(1L).nombre("Parada Modificada").build();

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/parada")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(paradaModificada)))
                .andExpect(status().isForbidden());
    }

    @Test
    void modificarParada_withAdminRole_AuthorizedTest() throws Exception {
        Parada paradaModificada = Parada.builder().id(1L).nombre("Parada Modificada").build();

        when(paradaService.modificarParada(paradaModificada))
                .thenReturn(java.util.Optional.of(paradaModificada));

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/parada")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(paradaModificada)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Parada Modificada"));
    }

    @Test
    void modificarParada_withAdminRole_NotFoundTest() throws Exception {
        Parada paradaModificada = Parada.builder().id(1L).nombre("Parada Modificada").build();

        when(paradaService.modificarParada(paradaModificada))
                .thenReturn(java.util.Optional.empty());

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/parada")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(paradaModificada)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Elemento no encontrado"));
    }

    @Test
    void modificarParada_conAuth_integrationViolationTest() throws Exception {
        Parada paradaModificada = Parada.builder().id(1L).nombre("Parada Duplicada").build();

        when(paradaService.modificarParada(paradaModificada))
                .thenThrow(new org.springframework.dao.DataIntegrityViolationException("Duplicate entry"));
        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/parada")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(paradaModificada)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Elemento duplicado."));
    }

    @Test
    void modificarParada_withAdminRole_InvalidDataTest() throws Exception {
        Parada paradaModificada = Parada.builder().id(1L).nombre("").build();

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/parada")
                        .with(user("admin").roles("ADMINISTRADOR"))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(paradaModificada)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].objectName").value("parada"))
                .andExpect(jsonPath("$[0].defaultMessage").exists());
    }

}
