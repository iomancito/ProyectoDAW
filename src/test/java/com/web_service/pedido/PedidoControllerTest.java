package com.web_service.pedido;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.web_service.lineaProduccion.LineaProduccion;
import com.web_service.log.LogService;
import com.web_service.material.Material;
import com.web_service.material.MaterialService;
import com.web_service.parada.Parada;
import com.web_service.pedidos.EstadoDTO;
import com.web_service.pedidos.EstadoPedido;
import com.web_service.pedidos.Pedido;
import com.web_service.pedidos.PedidoController;
import com.web_service.pedidos.PedidoRequestDTO;
import com.web_service.pedidos.PedidoService;
import com.web_service.security.CustomAuthenticationSuccessHandler;
import com.web_service.security.CustomUserDetails;
import com.web_service.security.WebSecurityConfig;
import com.web_service.usuario.RolUsuario;
import com.web_service.usuario.Usuario;

@WebMvcTest(PedidoController.class)
@Import(WebSecurityConfig.class)
@WithMockUser(username = "user", roles = {"USUARIO_ALMACEN"})
public class PedidoControllerTest {

	@Autowired
	private MockMvc mockMvc;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@MockitoBean
	private PedidoService pedidoService;
	
	@MockitoBean
	private LogService logService;
	
	@MockitoBean
	private MaterialService materialService;
	
	@MockitoBean
	private CustomAuthenticationSuccessHandler customAuthenticationSuccessHandler;
	
	@Test
	void nuevoPedido_noAuth() throws Exception {
		PedidoRequestDTO dto = new PedidoRequestDTO();
		dto.setCantidad(10);
		dto.setMaterialId(1L);
		
		//Material m = Material.builder().id(1L).nombre("Material 1").build();
		
	    mockMvc.perform(post("/api/pedidos")
	            .contentType("application/json")
	            .content(objectMapper.writeValueAsString(dto)))
	            .andExpect(status().isForbidden());
	}
	
	@Test
	void nuevoPedido_Auth_UsuarioLinea() throws Exception {
		PedidoRequestDTO dto = new PedidoRequestDTO();
		dto.setCantidad(10);
		dto.setMaterialId(1L);
		
		Material m = Material.builder().id(1L).nombre("Material 1").build();
		when(materialService.findById(1L)).thenReturn(java.util.Optional.of(m));
		
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		LineaProduccion lp = LineaProduccion.builder().id(1L).nombre("Linea 1").parada(p).build();
		Usuario u = Usuario.builder().id(1L).nombre("user").lineaAsignada(lp).rol(RolUsuario.USUARIO_LINEA).build();
		CustomUserDetails userDetails = new CustomUserDetails(u);
		
		Pedido pedidoGuardado = Pedido.builder()
				.cantidad(10)
				.material(m)
				.lineaProduccion(lp)
				.parada(p)
				.usuario(u)
				.estado(EstadoPedido.SOLICITADO)
				.build();
		when(pedidoService.nuevoPedidos(any(Pedido.class))).thenReturn(pedidoGuardado);
		
	    mockMvc.perform(
	    		post("/api/pedidos")
	            .contentType("application/json")
	            .with(user(userDetails))
	            .content(objectMapper.writeValueAsString(dto)))
	            .andExpect(status().isCreated())
	            .andExpect(jsonPath("$.cantidad").value(10))
	            .andExpect(jsonPath("$.material.id").value(1L))
	            .andExpect(jsonPath("$.estado").value("SOLICITADO"));
	}
	
	@Test
	void nuevoPedido_noAuth_UsuarioAdministrador() throws Exception {
		PedidoRequestDTO dto = new PedidoRequestDTO();
		dto.setCantidad(10);
		dto.setMaterialId(1L);
		
		Material m = Material.builder().id(1L).nombre("Material 1").build();
		when(materialService.findById(1L)).thenReturn(java.util.Optional.of(m));
		
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		LineaProduccion lp = LineaProduccion.builder().id(1L).nombre("Linea 1").parada(p).build();
		Usuario u = Usuario.builder().id(1L).nombre("user").lineaAsignada(lp).rol(RolUsuario.ADMINISTRADOR).build();
		CustomUserDetails userDetails = new CustomUserDetails(u);
		
		Pedido pedidoGuardado = Pedido.builder()
				.cantidad(10)
				.material(m)
				.lineaProduccion(lp)
				.parada(p)
				.usuario(u)
				.estado(EstadoPedido.SOLICITADO)
				.build();
		when(pedidoService.nuevoPedidos(any(Pedido.class))).thenReturn(pedidoGuardado);
		
	    mockMvc.perform(
	    		post("/api/pedidos")
	            .contentType("application/json")
	            .with(user(userDetails))
	            .content(objectMapper.writeValueAsString(dto)))
	            .andExpect(status().isForbidden());
	}
	
	@Test
	void nuevoPedido_noAuth_UsuarioAlamacen() throws Exception {
		PedidoRequestDTO dto = new PedidoRequestDTO();
		dto.setCantidad(10);
		dto.setMaterialId(1L);
		
		Material m = Material.builder().id(1L).nombre("Material 1").build();
		when(materialService.findById(1L)).thenReturn(java.util.Optional.of(m));
		
		Parada p = Parada.builder().id(1L).nombre("Parada 1").build();
		LineaProduccion lp = LineaProduccion.builder().id(1L).nombre("Linea 1").parada(p).build();
		Usuario u = Usuario.builder().id(1L).nombre("user").lineaAsignada(lp).rol(RolUsuario.USUARIO_ALMACEN).build();
		CustomUserDetails userDetails = new CustomUserDetails(u);
		
		Pedido pedidoGuardado = Pedido.builder()
				.cantidad(10)
				.material(m)
				.lineaProduccion(lp)
				.parada(p)
				.usuario(u)
				.estado(EstadoPedido.SOLICITADO)
				.build();
		when(pedidoService.nuevoPedidos(any(Pedido.class))).thenReturn(pedidoGuardado);
		
	    mockMvc.perform(
	    		post("/api/pedidos")
	            .contentType("application/json")
	            .with(user(userDetails))
	            .content(objectMapper.writeValueAsString(dto)))
	            .andExpect(status().isForbidden());
	}
	
	@Test
	void nuevoPedido_Auth_CantidadMenorUno() throws Exception {
		PedidoRequestDTO dto = new PedidoRequestDTO();
		dto.setCantidad(0);
		dto.setMaterialId(1L);
		
	    mockMvc.perform(
	    		post("/api/pedidos")
	            .contentType("application/json")
	            .with(user("user").roles("USUARIO_LINEA"))
	            .content(objectMapper.writeValueAsString(dto)))
	            .andExpect(status().isBadRequest());
	}
	
	@Test
	void nuevoPedido_Auth_CantidadMayorOnce() throws Exception {
		PedidoRequestDTO dto = new PedidoRequestDTO();
		dto.setCantidad(12);
		dto.setMaterialId(1L);
		
	    mockMvc.perform(
	    		post("/api/pedidos")
	            .contentType("application/json")
	            .with(user("user").roles("USUARIO_LINEA"))
	            .content(objectMapper.writeValueAsString(dto)))
	            .andExpect(status().isBadRequest());
	}
	
	@Test
	void nuevoPedido_Auth_MaterialNull() throws Exception {
		PedidoRequestDTO dto = new PedidoRequestDTO();
		dto.setCantidad(5);
		dto.setMaterialId(null);
		
	    mockMvc.perform(
	    		post("/api/pedidos")
	            .contentType("application/json")
	            .with(user("user").roles("USUARIO_LINEA"))
	            .content(objectMapper.writeValueAsString(dto)))
	            .andExpect(status().isBadRequest());
	}
	
	@Test
	void nuevoPedido_Auth_MaterialNoEncontrado() throws Exception {
		PedidoRequestDTO dto = new PedidoRequestDTO();
		dto.setCantidad(5);
		dto.setMaterialId(99L);
		
		when(materialService.findById(99L)).thenReturn(java.util.Optional.empty());
		
	    mockMvc.perform(
	    		post("/api/pedidos")
	            .contentType("application/json")
	            .with(user("user").roles("USUARIO_LINEA"))
	            .content(objectMapper.writeValueAsString(dto)))
	            .andExpect(status().isNotFound())
	            .andExpect(jsonPath("$.error").value("Material no encontrado"));
	}
	
	@Test
	void eliminarPedido_noAuth() throws Exception {
	    mockMvc.perform(
	    		delete("/api/pedidos/1")
	            .contentType("application/json"))
	            .andExpect(status().isForbidden());
	}
	
	@Test
	void eliminarPedido_noAuth_UsuarioAlmancen() throws Exception {
		when(pedidoService.eliminarPedido(1L, 
				new CustomUserDetails(null))).thenReturn(true);
	    mockMvc.perform(
	    		delete("/api/pedidos/1")
	            .contentType("application/json")
	            .with(user("user").roles("USUARIO_ALMACEN")))
	            .andExpect(status().isForbidden());
	}
	
	@Test
	void eliminarPedido_Auth_UsuarioAdministrador() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.ADMINISTRADOR).build());
	    when(pedidoService.eliminarPedido(1L, userDetails))
	        .thenReturn(true);

	    mockMvc.perform(
	            delete("/api/pedidos/1")
	                .contentType("application/json")
	                .with(user(userDetails)))
	        .andExpect(status().isNoContent());
	}
	
	@Test
	void eliminarPedido_Auth_UsuarioLinea() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).build());
	    when(pedidoService.eliminarPedido(1L, userDetails))
	        .thenReturn(true);

	    mockMvc.perform(
	            delete("/api/pedidos/1")
	                .contentType("application/json")
	                .with(user(userDetails)))
	        .andExpect(status().isNoContent());
	}
	
	@Test
	void eliminarPedido_Auth_PedidoNoEncontrado() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.ADMINISTRADOR).build());
	    when(pedidoService.eliminarPedido(1L, userDetails))
	        .thenReturn(false);

	    mockMvc.perform(
	            delete("/api/pedidos/1")
	                .contentType("application/json")
	                .with(user(userDetails)))
	        .andExpect(status().isNotFound())
	        .andExpect(jsonPath("$.error").value("Pedido no encontrado"));
	}
	
	@Test
	void listarPedidosAlmacen() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_ALMACEN).build());
		
	    mockMvc.perform(
	            post("/api/pedidos/almacen")
	                .contentType("application/json")
	                .with(user(userDetails))
	                .content("{}"))
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$").isArray());
	   }
	
	@Test
	void listarPedidosAlmacen_asAdministrador() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.ADMINISTRADOR).build());
		
	    mockMvc.perform(
	            post("/api/pedidos/almacen")
	                .contentType("application/json")
	                .with(user(userDetails))
	                .content("{}"))
	        .andExpect(status().isForbidden());
	}
	
	@Test
	void listarPedidosAlmacen_asUsuarioLinea() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).build());
		
	    mockMvc.perform(
	            post("/api/pedidos/almacen")
	                .contentType("application/json")
	                .with(user(userDetails))
	                .content("{}"))
	        .andExpect(status().isForbidden());
	}
	
	@Test
	void listarPedidosUsuario() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).build());
		
	    mockMvc.perform(
	            get("/api/pedidos/usuario")
	                .contentType("application/json")
	                .with(user(userDetails)))
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$").isArray());
	}
	
	@Test
	void listarPedidosUsuario_asAdministrador() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.ADMINISTRADOR).build());
		
	    mockMvc.perform(
	            get("/api/pedidos/usuario")
	                .contentType("application/json")
	                .with(user(userDetails)))
	        .andExpect(status().isForbidden());
	}
	
	@Test
	void listarPedidosUsuario_asUsuarioAlmacen() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_ALMACEN).build());
		
	    mockMvc.perform(
	            get("/api/pedidos/usuario")
	                .contentType("application/json")
	                .with(user(userDetails)))
	        .andExpect(status().isForbidden());
	}
	
	@Test
	void listarPedidosFiltros() throws Exception {
		
	    mockMvc.perform(
	            post("/api/pedidos/buscar")
	                .contentType("application/json")
	                .content("{}"))
	        .andExpect(status().isOk())
	        	.andExpect(jsonPath("$").isArray());
	}
	
	@Test
	void actualizarEstado_pedidoNoEncontrado() throws Exception {
		EstadoDTO dto = new EstadoDTO(EstadoPedido.PREPARANDO);
		when(pedidoService.findById(1L)).thenReturn(Optional.empty());
		
	    mockMvc.perform(
	    			put("/api/pedidos/1/estado")
	                .contentType("application/json")
	                .content(objectMapper.writeValueAsString(dto)))  			
	        .andExpect(status().isNotFound())
	        .andExpect(jsonPath("$.error").value("Pedido no encontrado"));
	}
	
	@Test
	void actualizarEstado_pedidoEstadoNull() throws Exception {
		EstadoDTO dto = new EstadoDTO(null);
		when(pedidoService.findById(1L)).thenReturn(Optional.of(new Pedido()));
		
	    mockMvc.perform(
	    			put("/api/pedidos/1/estado")
	                .contentType("application/json")
	                .content(objectMapper.writeValueAsString(dto)))  			
	        .andExpect(status().isBadRequest());
	}
	
	@Test
	@WithMockUser(username = "user", roles = {"USUARIO_LINEA"})
	void actualizarEstado_pedidoNoCoincideLinea_conUsuarioLinea() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA)
				.lineaAsignada(LineaProduccion.builder().id(1L).build())
				.build());
		EstadoDTO dto = new EstadoDTO(EstadoPedido.RECIBIDO);
		Pedido p = Pedido.builder().id(1L).estado(EstadoPedido.ENVIADO)
				.lineaProduccion(LineaProduccion.builder().id(2L).build())
				.build();
		
		when(pedidoService.findById(1L)).thenReturn(Optional.of(p));
		
	    mockMvc.perform(
	    			put("/api/pedidos/1/estado")
	                .contentType("application/json")
	                .content(objectMapper.writeValueAsString(dto))
	                .with(authentication(new UsernamePasswordAuthenticationToken(
	                        userDetails, null, userDetails.getAuthorities()))))
	        .andExpect(status().isForbidden());

	}
	
	@Test
	@WithMockUser(username = "user", roles = {"USUARIO_LINEA"})
	void actualizarEstado_pedidoSiCoincideLinea_conUsuarioLinea_cambia_enviado_a_recibido() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA)
				.lineaAsignada(LineaProduccion.builder().id(2L).build())
				.build());
		
		EstadoDTO estadoPosterior = new EstadoDTO(EstadoPedido.RECIBIDO);
		
		Pedido p = Pedido.builder().id(1L).estado(EstadoPedido.ENVIADO)
				.lineaProduccion(LineaProduccion.builder().id(2L).build())
				.build();
		Pedido pModificado = Pedido.builder().id(1L).estado(EstadoPedido.RECIBIDO)
				.lineaProduccion(LineaProduccion.builder().id(2L).build())
				.build();
		
		when(pedidoService.findById(1L)).thenReturn(Optional.of(p));
	    when(pedidoService.cambiarEstadoPedido(
	            eq(1L), 
	            any(EstadoDTO.class), 
	            any(CustomUserDetails.class))
	        ).thenReturn(Optional.of(pModificado));
	    mockMvc.perform(
	    			put("/api/pedidos/1/estado")
	                .contentType("application/json")
	                .content(objectMapper.writeValueAsString(estadoPosterior))
	                .with(authentication(new UsernamePasswordAuthenticationToken(
	                        userDetails, null, userDetails.getAuthorities()))))
	    		.andDo(print())
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$.estado").value("RECIBIDO"));
	}
	
	@Test
	@WithMockUser(username = "user", roles = {"USUARIO_LINEA"})
	void actualizarEstado_pedidoSiCoincideLinea_conUsuarioLinea_cambia_enviado_a_no_recibido() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA)
				.lineaAsignada(LineaProduccion.builder().id(2L).build())
				.build());
		
		EstadoDTO estadoPosterior = new EstadoDTO(EstadoPedido.NO_EXISTENCIAS);
		
		Pedido p = Pedido.builder().id(1L).estado(EstadoPedido.ENVIADO)
				.lineaProduccion(LineaProduccion.builder().id(2L).build())
				.build();
		Pedido pModificado = Pedido.builder().id(1L).estado(EstadoPedido.RECIBIDO)
				.lineaProduccion(LineaProduccion.builder().id(2L).build())
				.build();
		
		when(pedidoService.findById(1L)).thenReturn(Optional.of(p));
	    when(pedidoService.cambiarEstadoPedido(
	            eq(1L), 
	            any(EstadoDTO.class), 
	            any(CustomUserDetails.class))
	        ).thenReturn(Optional.of(pModificado));
	    mockMvc.perform(
	    			put("/api/pedidos/1/estado")
	                .contentType("application/json")
	                .content(objectMapper.writeValueAsString(estadoPosterior))
	                .with(authentication(new UsernamePasswordAuthenticationToken(
	                        userDetails, null, userDetails.getAuthorities()))))
	    		.andDo(print())
	        .andExpect(status().isForbidden());
	}
	
	@Test
	@WithMockUser(username = "user", roles = {"ADMINISTRADOR"})
	void actualizarEstado_asAdministrador() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.ADMINISTRADOR).build());
		EstadoDTO dto = new EstadoDTO(EstadoPedido.RECIBIDO);
		Pedido p = Pedido.builder().id(1L).estado(EstadoPedido.SOLICITADO).build();
		Pedido pModificado = Pedido.builder().id(1L).estado(EstadoPedido.RECIBIDO).build();
		
		when(pedidoService.findById(1L)).thenReturn(Optional.of(p));
	    when(pedidoService.cambiarEstadoPedido(
	            eq(1L), 
	            any(EstadoDTO.class), 
	            any(CustomUserDetails.class))
	        ).thenReturn(Optional.of(pModificado));
	    mockMvc.perform(
	    			put("/api/pedidos/1/estado")
	                .contentType("application/json")
	                .content(objectMapper.writeValueAsString(dto))
	                .with(authentication(new UsernamePasswordAuthenticationToken(
	                        userDetails, null, userDetails.getAuthorities()))))
	    		.andDo(print())
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$.estado").value("RECIBIDO"));
	}
	
	@Test
	@WithMockUser(username = "user", roles = {"USUARIO_ALMACEN"})
	void actualizarEstado_asUsuarioAlmacen_aEstadoRecibido() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_ALMACEN).build());
		EstadoDTO dto = new EstadoDTO(EstadoPedido.RECIBIDO);
		Pedido p = Pedido.builder().id(1L).estado(EstadoPedido.SOLICITADO).build();
		
		when(pedidoService.findById(1L)).thenReturn(Optional.of(p));
	    mockMvc.perform(
	    			put("/api/pedidos/1/estado")
	                .contentType("application/json")
	                .content(objectMapper.writeValueAsString(dto))
	                .with(authentication(new UsernamePasswordAuthenticationToken(
	                        userDetails, null, userDetails.getAuthorities()))))
	    		.andDo(print())
	        .andExpect(status().isForbidden());
	}
	
	@Test
	@WithMockUser(username = "user", roles = {"USUARIO_ALMACEN"})
	void actualizarEstado_asUsuarioAlmacen_EstadoPrevioRecibido() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_ALMACEN).build());
		EstadoDTO dto = new EstadoDTO(EstadoPedido.PREPARANDO);
		Pedido p = Pedido.builder().id(1L).estado(EstadoPedido.RECIBIDO).build();
		
		when(pedidoService.findById(1L)).thenReturn(Optional.of(p));
	    mockMvc.perform(
	    			put("/api/pedidos/1/estado")
	                .contentType("application/json")
	                .content(objectMapper.writeValueAsString(dto))
	                .with(authentication(new UsernamePasswordAuthenticationToken(
	                        userDetails, null, userDetails.getAuthorities()))))
	    		.andDo(print())
	        .andExpect(status().isForbidden());
	}
	
	@Test
	@WithMockUser(username = "user", roles = {"USUARIO_ALMACEN"})
	void actualizarEstado_asUsuarioAlmacen_cambia_solicitado_a_preparando() throws Exception {
		CustomUserDetails userDetails = new CustomUserDetails(
				Usuario.builder().id(1L).rol(RolUsuario.USUARIO_ALMACEN).build());
		EstadoDTO dto = new EstadoDTO(EstadoPedido.PREPARANDO);
		Pedido p = Pedido.builder().id(1L).estado(EstadoPedido.SOLICITADO).build();
		Pedido pModificado = Pedido.builder().id(1L).estado(EstadoPedido.PREPARANDO).build();
		
		when(pedidoService.findById(1L)).thenReturn(Optional.of(p));
	    when(pedidoService.cambiarEstadoPedido(
	            eq(1L), 
	            any(EstadoDTO.class), 
	            any(CustomUserDetails.class))
	        ).thenReturn(Optional.of(pModificado));
	    mockMvc.perform(
	    			put("/api/pedidos/1/estado")
	                .contentType("application/json")
	                .content(objectMapper.writeValueAsString(dto))
	                .with(authentication(new UsernamePasswordAuthenticationToken(
	                        userDetails, null, userDetails.getAuthorities()))))
	    		.andDo(print())
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$.estado").value("PREPARANDO"));
	}
}	
