package com.web_service.nave;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

@WebMvcTest(NaveController.class)
@Import(WebSecurityConfig.class)
@WithMockUser(username = "user", roles = { "USUARIO_LINEA" })
public class NaveControllerTest {

        @MockitoBean
        private NaveService naveService;

        @MockitoBean
        private LogService logService;

        @MockitoBean
        private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Test
        void listarNacesTest() throws Exception {
                Nave nave1 = Nave.builder().id(1L).nombre("Nave 1").build();
                Nave nave2 = Nave.builder().id(2L).nombre("Nave 2").build();

                when(naveService.listarNaves()).thenReturn(List.of(nave1, nave2));

                mockMvc.perform(get("/api/nave"))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType("application/json"))
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        void nuevaNave_UnauthorizedTest() throws Exception {
                Nave nuevaNave = Nave.builder().nombre("Nueva Nave").build();

                mockMvc.perform(
                                post("/api/nave")
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(nuevaNave)))
                                .andExpect(status().isForbidden());
        }

        @Test
        void nuevaNave_withAdminRole_AuthorizedTest() throws Exception {
                Nave nuevaNave = Nave.builder().nombre("Nueva Nave").build();

                when(naveService.nuevaNave(nuevaNave))
                                .thenReturn(nuevaNave);

                mockMvc.perform(
                                post("/api/nave")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(nuevaNave)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.nombre").value("Nueva Nave"));
        }

        @Test
        void nuevaNave_withAdminRole_InvalidDataTest() throws Exception {
                Nave nuevaNave = Nave.builder().nombre("").build();

                mockMvc.perform(
                                post("/api/nave")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(nuevaNave)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("nave"))
                                .andExpect(jsonPath("$[0].defaultMessage").exists());
        }

        @Test
        void nuevaNave_conAuth_integrationViolationTest() throws Exception {
                Nave nuevaNave = Nave.builder().nombre("Nave Duplicada").build();

                when(naveService.nuevaNave(nuevaNave))
                                .thenThrow(new org.springframework.dao.DataIntegrityViolationException(
                                                "Duplicate entry"));
                mockMvc.perform(
                                post("/api/nave")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(nuevaNave)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("Elemento duplicado."));
        }

        @Test
        void eliminarNave_UnauthorizedTest() throws Exception {
                mockMvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                                .delete("/api/nave/1"))
                                .andExpect(status().isForbidden());
        }

        @Test
        void eliminarNave_withAdminRole_AuthorizedTest() throws Exception {
                when(naveService.eliminarNave(1L)).thenReturn(true);

                mockMvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                                .delete("/api/nave/1")
                                                .with(user("admin").roles("ADMINISTRADOR")))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Elemento nave eliminado."));
        }

        @Test
        void eliminarNave_withAdminRole_NotFoundTest() throws Exception {
                when(naveService.eliminarNave(1L)).thenReturn(false);

                mockMvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                                .delete("/api/nave/1")
                                                .with(user("admin").roles("ADMINISTRADOR")))
                                .andExpect(status().isNotFound())
                                .andExpect(content().string("Elemento no encontrado."));
        }

        @Test
        void modificarNave_UnauthorizedTest() throws Exception {
                Nave naveModificada = Nave.builder().id(1L).nombre("Nave Modificada").build();

                mockMvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/nave")
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(naveModificada)))
                                .andExpect(status().isForbidden());
        }

        @Test
        void modificarNave_withAdminRole_AuthorizedTest() throws Exception {
                Nave naveModificada = Nave.builder().id(1L).nombre("Nave Modificada").build();

                when(naveService.modificarNave(naveModificada))
                                .thenReturn(java.util.Optional.of(naveModificada));

                mockMvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/nave")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(naveModificada)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.nombre").value("Nave Modificada"));
        }

        @Test
        void modificarNave_withAdminRole_NotFoundTest() throws Exception {
                Nave naveModificada = Nave.builder().id(1L).nombre("Nave Modificada").build();

                when(naveService.modificarNave(naveModificada))
                                .thenReturn(java.util.Optional.empty());

                mockMvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/nave")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(naveModificada)))
                                .andExpect(status().isNotFound())
                                .andExpect(content().string("Elemento no encontrado."));
        }

        @Test
        void modificarNave_withAdminRole_InvalidDataTest() throws Exception {
                Nave naveModificada = Nave.builder().id(1L).nombre("").build();
                when(naveService.modificarNave(naveModificada))
                                .thenThrow(new org.springframework.dao.DataIntegrityViolationException(
                                                "Duplicate entry"));
                mockMvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/nave")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(naveModificada)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("nave"))
                                .andExpect(jsonPath("$[0].defaultMessage").exists());
        }

        @Test
        void modificarNave_conAuth_integrationViolationTest() throws Exception {
                Nave naveModificada = Nave.builder().id(1L).nombre("").build();

                mockMvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/nave")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(naveModificada)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("nave"))
                                .andExpect(jsonPath("$[0].defaultMessage").exists());
        }
}
