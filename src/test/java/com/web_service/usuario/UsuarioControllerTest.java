package com.web_service.usuario;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.web_service.lineaProduccion.LineaProduccion;
import com.web_service.log.LogService;
import com.web_service.security.CustomAuthenticationSuccessHandler;
import com.web_service.security.WebSecurityConfig;

@WebMvcTest(UsuarioController.class)
@Import(WebSecurityConfig.class)
@WithMockUser(username = "user", roles = { "USUARIO_LINEA" })
public class UsuarioControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private UsuarioService usuarioService;
        
        @MockitoBean
        private LogService logService;

        @MockitoBean
        private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;

        @Test
        void nuevoUsuario_Unauthorized() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("nuevo@usuario.com");
                nuevoUsuario.setPassword("password123");
                nuevoUsuario.setRol(RolUsuario.USUARIO_LINEA);

                mockMvc.perform(
                                post("/api/usuario")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andExpect(status().isForbidden());
        }

        @Test
        void nuevoUsuario_Auth_UsuarioAlmacen() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("nuevo@usuario.com");
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);
                when(usuarioService.nuevoUsuario(any(Usuario.class))).thenReturn(nuevoUsuario);
                mockMvc.perform(
                                post("/api/usuario")
                                        .contentType("application/json")
                                        .with(user("admin").roles("ADMINISTRADOR"))
                                        .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isCreated());
        }

        @Test
        void nuevoUsuario_Auth_UsuarioAdmin() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("nuevo@usuario.com");
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.ADMINISTRADOR);
                when(usuarioService.nuevoUsuario(any(Usuario.class))).thenReturn(nuevoUsuario);
                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isCreated());
        }

        @Test
        void nuevoUsuario_Auth_UsuarioLinea_SinLinea() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("nuevo@usuario.com");
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.USUARIO_LINEA);
                when(usuarioService.nuevoUsuario(any(Usuario.class))).thenReturn(nuevoUsuario);
                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest());
        }

        @Test
        void nuevoUsuario_Auth_UsuarioLinea_ConLinea() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("nuevo@usuario.com");
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.USUARIO_LINEA);
                LineaProduccion linea = new LineaProduccion();
                linea.setId(1L);
                nuevoUsuario.setLineaAsignada(linea);
                when(usuarioService.nuevoUsuario(any(Usuario.class))).thenReturn(nuevoUsuario);
                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isCreated());
        }

        @Test
        void nuevoUsuario_Auth_IntegrityViolation() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("nuevo@usuario.com");
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);

                when(usuarioService.nuevoUsuario(any(Usuario.class)))
                                .thenThrow(new DataIntegrityViolationException("Duplicate entry"));
                mockMvc.perform(
                                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("Elemento duplicado."));
        }

        @Test
        void nuevoUsuario_Auth_InvalidData_Nombre_Null() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre(null); // Nombre inválido
                nuevoUsuario.setEmail("nuevo@usuario.com");
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);

                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("usuario"))
                                .andExpect(jsonPath("$[0].field").value("nombre"));
        }

        @Test
        void nuevoUsuario_Auth_InvalidData_Nombre_Menor5Caracteres() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre(""); // Nombre inválido
                nuevoUsuario.setEmail("nuevo@usuario.com");
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);

                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("usuario"))
                                .andExpect(jsonPath("$[0].field").value("nombre"));
        }

        @Test
        void nuevoUsuario_Auth_InvalidData_Nombre_Mayor20Caracteres() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Este nombre es demasiado largo para ser válido"); // Nombre inválido
                nuevoUsuario.setEmail("nuevo@usuario.com");
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);

                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("usuario"))
                                .andExpect(jsonPath("$[0].field").value("nombre"));
        }

        @Test
        void nuevoUsuario_Auth_InvalidData_Email_Vacio() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail(""); // Email inválido
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);

                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("usuario"))
                                .andExpect(jsonPath("$[0].field").value("email"));
        }

        @Test
        void nuevoUsuario_Auth_InvalidData_Email_Invalido() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("invalid-email"); // Email inválido
                nuevoUsuario.setPassword("Passwordvalido1!");
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);

                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("usuario"))
                                .andExpect(jsonPath("$[0].field").value("email"));
        }

        @Test
        void nuevoUsuario_Auth_InvalidData_Password_Vacio() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("email@valido.com");
                nuevoUsuario.setPassword(""); // Password inválido
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);
                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("usuario"))
                                .andExpect(jsonPath("$[0].field").value("password"));
        }

        @Test
        void nuevoUsuario_Auth_InvalidData_Password_Pattern() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("email@valido.com");
                nuevoUsuario.setPassword("12345678"); // Password inválido
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);
                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("usuario"))
                                .andExpect(jsonPath("$[0].field").value("password"));
        }

        @Test
        void nuevoUsuario_Auth_InvalidData_Password_Null() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("email@valido.com");
                nuevoUsuario.setPassword(null); // Password inválido
                nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);
                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("usuario"))
                                .andExpect(jsonPath("$[0].field").value("password"));
        }

        @Test
        void nuevoUsuario_Auth_InvalidData_Rol_Null() throws Exception {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre("Nuevo Usuario");
                nuevoUsuario.setEmail("email@valido.com");
                nuevoUsuario.setPassword("Passwordvalido1!!"); // Password válido
                nuevoUsuario.setRol(null); // Rol inválido
                mockMvc.perform(
                                post("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(nuevoUsuario)))
                                .andDo(print())
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$[0].objectName").value("usuario"))
                                .andExpect(jsonPath("$[0].field").value("rol"));
        }

        @Test
        void modificarUsuario_Unauthorized() throws Exception {
                Usuario usuarioModificado = new Usuario();
                usuarioModificado.setId(1L);
                usuarioModificado.setNombre("Usuario Modificado");
                usuarioModificado.setEmail("email@valido.com");
                mockMvc.perform(
                                put("/api/usuario")
                                                .contentType("application/json")
                                                .content(objectMapper.writeValueAsString(usuarioModificado)))
                                .andDo(print())
                                .andExpect(status().isForbidden());
        }

        @Test
        void modificarUsuario_Authorized_sinPassword() throws Exception {
                Usuario usuarioModificado = new Usuario();
                usuarioModificado.setId(1L);
                usuarioModificado.setNombre("Usuario Modificado");
                usuarioModificado.setEmail("email@valido.com");
                usuarioModificado.setRol(RolUsuario.ADMINISTRADOR); // Agregamos el rol requerido
                // usuarioModificado.setPassword("Passwordvalido1!"); // Agregamos password
                // válido
                when(usuarioService.modificarUsuario(any(Usuario.class)))
                                .thenReturn(java.util.Optional.of(usuarioModificado));
                mockMvc.perform(
                                put("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(usuarioModificado)))
                                .andDo(print())
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(usuarioModificado.getId()))
                                .andExpect(jsonPath("$.nombre").value(usuarioModificado.getNombre()))
                                .andExpect(jsonPath("$.email").value(usuarioModificado.getEmail()));
        }

        @Test
        void modificarUsuario_Authorized_conPasswordValido() throws Exception {
                Usuario usuarioModificado = new Usuario();
                usuarioModificado.setId(1L);
                usuarioModificado.setNombre("Usuario Modificado");
                usuarioModificado.setEmail("email@valido.com");
                usuarioModificado.setPassword("Passwordvalido1!");
                usuarioModificado.setRol(RolUsuario.ADMINISTRADOR); // Agregamos el rol requerido
                // usuarioModificado.setPassword("Passwordvalido1!"); // Agregamos password
                // válido
                when(usuarioService.modificarUsuario(any(Usuario.class)))
                                .thenReturn(java.util.Optional.of(usuarioModificado));
                mockMvc.perform(
                                put("/api/usuario")
                                                .contentType("application/json")
                                                .with(user("admin").roles("ADMINISTRADOR"))
                                                .content(objectMapper.writeValueAsString(usuarioModificado)))
                                .andDo(print())
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(usuarioModificado.getId()))
                                .andExpect(jsonPath("$.nombre").value(usuarioModificado.getNombre()))
                                .andExpect(jsonPath("$.email").value(usuarioModificado.getEmail()));
        }
        
        @Test
        void eliminarUsuario_Unauthorized() throws Exception {
				mockMvc.perform(
								delete("/api/usuario/{id}", 1L))
								.andDo(print())
								.andExpect(status().isForbidden());
		}
        
        @Test
        void eliminarUsuario_Authorized() throws Exception {
				when(usuarioService.eliminarUsuario(1L)).thenReturn(true);
				mockMvc.perform(
								delete("/api/usuario/{id}", 1L)
								.with(user("admin").roles("ADMINISTRADOR")))
								.andDo(print())
								.andExpect(status().isOk());
		}
        
        @Test
        void eliminarUsuario_Authorized_NotFound() throws Exception {
        			when(usuarioService.eliminarUsuario(1L)).thenReturn(false);
        				mockMvc.perform(
        						delete("/api/usuario/{id}", 1L)
								.with(user("admin").roles("ADMINISTRADOR")))
								.andDo(print())
								.andExpect(status().isNotFound());
        }
        
        @Test
        void eliminarUsuario_Authorized_nullId() throws Exception {
        			mockMvc.perform(
							delete("/api/usuario/{id}", (Object) null)
							.with(user("admin").roles("ADMINISTRADOR")))
        										.andDo(print())
        										.andExpect(status().isNotFound());
        }
        
        @Test
        void eliminarUsuario_Authorized_sinId() throws Exception {
        			mockMvc.perform(
							delete("/api/usuario/")
							.with(user("admin").roles("ADMINISTRADOR")))
        										.andDo(print())
        										.andExpect(status().isNotFound());
        }
        
        @Test
        void eliminarUsuario_Authorized_sinId2() throws Exception {
        			mockMvc.perform(
							delete("/api/usuario")
							.with(user("admin").roles("ADMINISTRADOR")))
        										.andDo(print())
        										.andExpect(status().isNotFound());
        }
        
        @Test
        void listarUsuarios() throws Exception {
        		Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setNombre("Nuevo Usuario");
            nuevoUsuario.setEmail("nuevo@usuario.com");
            nuevoUsuario.setPassword("Passwordvalido1!");
            nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);
            List<Usuario> listaUsuario = List.of(nuevoUsuario);
            
            when(usuarioService.listarUsuarios()).thenReturn(listaUsuario);
        					mockMvc.perform(
        							get("/api/usuario")
        							.contentType("application/json"))
        							.andExpect(status().isOk())
        							.andExpect(jsonPath("$[0].nombre").value("Nuevo Usuario"))
        							.andExpect(jsonPath("$.length()").value(1));
        	}
        
        @Test
        void listarUsuariosNombre() throws Exception {
			Usuario nuevoUsuario = new Usuario();
			nuevoUsuario.setNombre("Nuevo Usuario");
			nuevoUsuario.setEmail("nuevo@usuario.com");
			nuevoUsuario.setPassword("Passwordvalido1!");
			nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);
			List<Usuario> listaUsuario = List.of(nuevoUsuario);
			
			when(usuarioService.buscarUsuarioNombre("uevo")).thenReturn(listaUsuario);
						mockMvc.perform(
								get("/api/usuario/nombre/{nombre}", "uevo")
								.contentType("application/json"))
						.andDo(print())
								.andExpect(status().isOk())
								.andExpect(jsonPath("$[0].nombre").value("Nuevo Usuario"))
								.andExpect(jsonPath("$.length()").value(1));
        }
        
        @Test
        void listarUsuariosNombre_Vacio() throws Exception {
			when(usuarioService.buscarUsuarioNombre("")).thenReturn(List.of());
			mockMvc.perform(
					get("/api/usuario/nombre/")
					.contentType("application/json"))
					.andDo(print())
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.length()").value(0));
        	}
        
        @Test
        void listarUsuariosNombre_Vacio2() throws Exception {
			when(usuarioService.buscarUsuarioNombre("")).thenReturn(List.of());
			mockMvc.perform(
					get("/api/usuario/nombre")
					.contentType("application/json"))
					.andDo(print())
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.length()").value(0));
        	}
        
        @Test
        void listarUsuariosEmail() throws Exception {
			Usuario nuevoUsuario = new Usuario();
			nuevoUsuario.setNombre("Nuevo Usuario");
			nuevoUsuario.setEmail("nuevo@usuario.com");
			nuevoUsuario.setPassword("Passwordvalido1!");
			nuevoUsuario.setRol(RolUsuario.USUARIO_ALMACEN);
			List<Usuario> listaUsuario = List.of(nuevoUsuario);
			
			when(usuarioService.buscarUsuarioEmail("@usu")).thenReturn(listaUsuario);
						mockMvc.perform(
								get("/api/usuario/email/{email}", "@usu")
								.contentType("application/json"))
						.andDo(print())
								.andExpect(status().isOk())
								.andExpect(jsonPath("$[0].nombre").value("Nuevo Usuario"))
								.andExpect(jsonPath("$.length()").value(1));
        }
        
        @Test
        void listarUsuariosEmail_Vacio() throws Exception {
			when(usuarioService.buscarUsuarioEmail("")).thenReturn(List.of());
			mockMvc.perform(
					get("/api/usuario/email/")
					.contentType("application/json"))
					.andDo(print())
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.length()").value(0));
        	}
        
        @Test
        void listarUsuariosEmail_Vacio2() throws Exception {
			when(usuarioService.buscarUsuarioEmail("")).thenReturn(List.of());
			mockMvc.perform(
					get("/api/usuario/email")
					.contentType("application/json"))
					.andDo(print())
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.length()").value(0));
        	}
}
