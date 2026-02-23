package com.web_service.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException;

import com.web_service.lineaProduccion.LineaProduccion;
import com.web_service.log.LogService;
import com.web_service.material.Material;
import com.web_service.parada.Parada;
import com.web_service.pedidos.EstadoDTO;
import com.web_service.pedidos.EstadoPedido;
import com.web_service.pedidos.Pedido;
import com.web_service.pedidos.PedidoRepository;
import com.web_service.pedidos.PedidoServicieImplementation;
import com.web_service.security.CustomUserDetails;
import com.web_service.usuario.RolUsuario;
import com.web_service.usuario.Usuario;

@ExtendWith(MockitoExtension.class)
public class PedidoSerciveTest {

	@Mock
	private PedidoRepository pedidoRepository;
	
	@Mock
	private LogService logService;
	
	@InjectMocks
	private PedidoServicieImplementation pedidoService;
	
	@Test
	void nuevoPedidoDebeGuardar() {
		LineaProduccion linea = LineaProduccion.builder()
				.id(1L)
				.nombre("linea1")
				.build();
		Pedido pedido = Pedido.builder()
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").lineaAsignada(linea).build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").id(1L).build())
				.lineaProduccion(linea)
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
		
		when(pedidoRepository.save(pedido)).thenReturn(pedido);
		Pedido result = pedidoService.nuevoPedidos(pedido);
		
		assertNotNull(result);
		assertEquals("Tornillo", result.getMaterial().getNombre());
		
		verify(pedidoRepository, times(1)).save(pedido);
		verify(logService, times(1)).registra("CREAR", "PEDIDO", "N/A", pedido.toString(), true);
	}
	
	@Test
	void nuevoPedido_noDeberiaGuardarSiCantidadNoPositiva() {
		LineaProduccion linea = LineaProduccion.builder()
				.id(1L)
				.nombre("linea1")
				.build();
		Pedido pedido = Pedido.builder()
				.cantidad(0)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").lineaAsignada(linea).build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(linea)
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
		
		Pedido result = pedidoService.nuevoPedidos(pedido);
		assertEquals(null, result);
		
		verify(pedidoRepository, times(0)).save(pedido);
		verify(logService, times(1)).registra("CREAR", "PEDIDO", "N/A", "N/A", false);
	}
	
	@Test
	void nuevoPedido_noDeberiaGuardarSiCantidadMayorQue11() {
		LineaProduccion linea = LineaProduccion.builder()
				.id(1L)
				.nombre("linea1")
				.build();
		Pedido pedido = Pedido.builder()
				.cantidad(12)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").lineaAsignada(linea).build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(linea)
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
		
		Pedido result = pedidoService.nuevoPedidos(pedido);
		assertEquals(null, result);
		
		verify(pedidoRepository, times(0)).save(pedido);
		verify(logService, times(1)).registra("CREAR", "PEDIDO", "N/A", "N/A", false);
	}
	
	@Test
	void nuevoPedido_noDeberiaGuardarSiMaterialNull() {
		LineaProduccion linea = LineaProduccion.builder()
				.id(1L)
				.nombre("linea1")
				.build();
		Pedido pedido = Pedido.builder()
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").lineaAsignada(linea).build())
				.lineaProduccion(linea)
				.material(null)
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
		
		Pedido result = pedidoService.nuevoPedidos(pedido);
		assertEquals(null, result);
		
		verify(pedidoRepository, times(0)).save(pedido);
		verify(logService, times(1)).registra("CREAR", "PEDIDO", "N/A", "N/A", false);
	}
	
	@Test
	void nuevoPedido_deberiaLanzarExcepcionSiDuplicado() {
		LineaProduccion linea = LineaProduccion.builder()
				.id(1L)
				.nombre("linea1")
				.build();
		Pedido pedido = Pedido.builder()
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").lineaAsignada(linea).build())
				.lineaProduccion(linea)
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
		
		when(pedidoRepository.save(pedido))
		.thenThrow(new DataIntegrityViolationException("Duplicado"));
		
		assertThrows(DataIntegrityViolationException.class,
				() -> pedidoService.nuevoPedidos(pedido));
		
		verify(pedidoRepository, times(1)).save(pedido);
		verify(logService, times(1)).registra("CREAR", "PEDIDO", "N/A", "Duplicado", false);
	}
	
	@Test
	void eliminarPedido_deberiaEliminarSiEsxiteEsPropietario() {
		//misma liena para usuario y pedido
		LineaProduccion linea = LineaProduccion.builder()
				.id(1L)
				.nombre("linea1")
				.build();
		Pedido pedido = Pedido.builder()
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").lineaAsignada(linea).build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(linea)
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
		
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		boolean resutl = pedidoService.eliminarPedido(1L, new CustomUserDetails(pedido.getUsuario()));
		
		assertEquals(true, resutl);
		
		verify(pedidoRepository, times(1)).deleteById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "PEDIDO", "1", "N/A", true);
	}
	
	@Test
	void eliminarPedido_noDeberiaEliminarSiNoExiste() {
		when(pedidoRepository.findById(1L)).thenReturn(Optional.empty());
		boolean result = pedidoService.eliminarPedido(1L, new CustomUserDetails(new Usuario()));
		
		assertEquals(false, result);
		verify(pedidoRepository, times(1)).findById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "PEDIDO", "1", "N/A", false);
	}
	
	@Test
	void eliminarPedido_DeberiaEliminarSiNoEsPropietarioPeroComparteLinea() {
		LineaProduccion linea = LineaProduccion.builder()
				.id(1L)
				.nombre("linea1")
				.build();
		Pedido pedido = Pedido.builder()
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").lineaAsignada(linea).build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(linea)
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
		//Usuario con otra linea
		Usuario u2 = Usuario.builder()
				.nombre("user2")
				.rol(RolUsuario.USUARIO_LINEA)
				.lineaAsignada(LineaProduccion.builder().id(1L).nombre("linea2").build())
				.build();
		
		u2.setRol(RolUsuario.USUARIO_LINEA);
		u2.setId(2L); // Hacemos que el usuario que intenta eliminar no sea el propietario del pedido
		
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		boolean result = pedidoService.eliminarPedido(1L, new CustomUserDetails(u2));
		assertEquals(true, result);
		
		verify(pedidoRepository, times(1)).deleteById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "PEDIDO", "1", "N/A", true);
	}
	
	@Test
	void eliminarPedido_noDeberiaEliminarSiNoEsAdminNoPropietario() {
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
		Usuario u = Usuario.builder()
				.id(2L)
				.rol(RolUsuario.USUARIO_LINEA)
				.nombre("user2")
				.lineaAsignada(LineaProduccion.builder().id(2L).nombre("linea2").build())
				.build();
		
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		boolean result = pedidoService.eliminarPedido(1L, new CustomUserDetails(u));
		
		assertEquals(false, result);
		
		verify(pedidoRepository, times(0)).deleteById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "PEDIDO", "1", "No autorizado", false);
	}
	
	@Test
	void eliminarPedido_deberiaEliminarSiEsAdmin() {
		//pedido con linea 1
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
		//Usuario admin con linea 2
		Usuario u = Usuario.builder()
				.id(2L)
				.rol(RolUsuario.ADMINISTRADOR)
				.nombre("user2")
				.lineaAsignada(LineaProduccion.builder().id(2L).nombre("linea2").build())
				.build();
		
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		boolean result = pedidoService.eliminarPedido(1L, new CustomUserDetails(u));
		
		assertEquals(true, result);
		
		verify(pedidoRepository, times(1)).deleteById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "PEDIDO", "1", "N/A", true);
	}
	@Test
	void modificarEstadoPedido_NoModificaSiUsuaiorAlmacenEstadoNuevoRecibido() {
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_ALMACEN).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
				
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(EstadoPedido.RECIBIDO), new CustomUserDetails(pedido.getUsuario()));
		
		assertNotNull(result);
		assertEquals(false, result.isPresent());
		
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(0)).save(pedido);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", pedido.getId().toString(), "N/A", false);	
	}
	
	@Test
	void modificarEstadoPedido_ModificaSiUsuaiorAlmacenEstadoNuevoNoRecibido() {
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_ALMACEN).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
				
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		Pedido inicial = new Pedido();
		BeanUtils.copyProperties(pedido, inicial);
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(EstadoPedido.ENVIADO), new CustomUserDetails(pedido.getUsuario()));
		
		assertNotNull(result);
		assertEquals(true, result.isPresent());
		assertEquals(EstadoPedido.ENVIADO, result.get().getEstado());
		assertEquals(1L, result.get().getId());
		assertEquals(5, result.get().getCantidad());
		assertEquals("user", result.get().getUsuario().getNombre());
		assertEquals("Tornillo", result.get().getMaterial().getNombre());
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(1)).save(pedido);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", inicial.toString(), result.get().toString(), true);	
	}
	
	@Test
	void modificarEstadoPedido_NoModificaSiUsuarioLineaEstadoActualNoEnviando() {
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
			
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(EstadoPedido.RECIBIDO), new CustomUserDetails(pedido.getUsuario()));
		
		assertNotNull(result);
		assertEquals(true, result.isPresent());
		assertEquals(EstadoPedido.PREPARANDO, result.get().getEstado());
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(0)).save(pedido);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", pedido.getId().toString(), "N/A", false);
	}
	
	@Test
	void modificarEstadoPedido_NoModificaSiUsuarioLineaEstadoNuevoNoRecibido() {
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.ENVIADO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
			
		
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(EstadoPedido.PREPARANDO), new CustomUserDetails(pedido.getUsuario()));
		
		assertNotNull(result);
		assertEquals(false, result.isPresent());
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(0)).save(pedido);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", pedido.getId().toString(), "N/A", false);
	}
	
	@Test
	void modificarEstadoPedido_ModificaSiUsuarioLineaEstadoNuevoRecibidoEstadoActualEnviando() {
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.ENVIADO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
			
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		Pedido inicial = new Pedido();
		BeanUtils.copyProperties(pedido, inicial);
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(EstadoPedido.RECIBIDO), new CustomUserDetails(pedido.getUsuario()));
		
		assertNotNull(result);
		assertEquals(true, result.isPresent());
		assertEquals(EstadoPedido.RECIBIDO, result.get().getEstado());
		assertEquals(1L, result.get().getId());
		assertEquals(5, result.get().getCantidad());
		assertEquals("user", result.get().getUsuario().getNombre());
		assertEquals("Tornillo", result.get().getMaterial().getNombre());
		
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(1)).save(pedido);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", inicial.toString(), result.get().toString(), true);	
	}
	
	@Test
	void modificarEstadoPedido_ModificaSiUsuarioAdminCualquierEstado() {
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.ADMINISTRADOR).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
			
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		Pedido inicial = new Pedido();
		BeanUtils.copyProperties(pedido, inicial);
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(EstadoPedido.RECIBIDO), new CustomUserDetails(pedido.getUsuario()));
		
		assertNotNull(result);
		assertEquals(true, result.isPresent());
		assertEquals(EstadoPedido.RECIBIDO, result.get().getEstado());
		assertEquals(1L, result.get().getId());
		assertEquals(5, result.get().getCantidad());
		assertEquals("user", result.get().getUsuario().getNombre());
		assertEquals("Tornillo", result.get().getMaterial().getNombre());
		
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(1)).save(pedido);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", inicial.toString(), result.get().toString(), true);	
	}
	
	@Test
	@SuppressWarnings("null")
	void modificarEstadoPedido_NoModificaSiNoExistePedido() {
		Usuario u = Usuario.builder()
				.id(1L)
				.rol(RolUsuario.ADMINISTRADOR)
				.nombre("user")
				.build();
		
		when(pedidoRepository.findById(1L)).thenReturn(Optional.empty());
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(EstadoPedido.RECIBIDO), new CustomUserDetails(u));
		
		assertNotNull(result);
		assertEquals(false, result.isPresent());
		
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(0)).save(null);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", "1", "N/A", false);	
	}
	
	@Test
	void modificarEstadoPedido_NoModificaSiEstadoIgual() {
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.ADMINISTRADOR).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
			
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(EstadoPedido.PREPARANDO), new CustomUserDetails(pedido.getUsuario()));
		
		assertNotNull(result);
		assertEquals(true, result.isPresent());
		assertEquals(EstadoPedido.PREPARANDO, result.get().getEstado());
		
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(0)).save(pedido);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", pedido.getId().toString(), "N/A", false);	
	}
	
	@Test
	void modificarEstadoPedido_NoModificaSiEstadoNull() {
		Pedido pedido = Pedido.builder()
				.id(1L)
				.cantidad(5)
				.estado(EstadoPedido.PREPARANDO)
				.usuario(Usuario.builder().id(1L).rol(RolUsuario.ADMINISTRADOR).nombre("user").build())
				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
				.parada(Parada.builder().nombre("parada1").build())
				.fecha(LocalDateTime.now())
				.build();
			
		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(null), new CustomUserDetails(pedido.getUsuario()));
		
		assertNotNull(result);
		assertEquals(true, result.isPresent());
		assertEquals(EstadoPedido.PREPARANDO, result.get().getEstado());
		
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(0)).save(pedido);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", pedido.getId().toString(), "N/A", false);	
	}
	
	@SuppressWarnings("null")
	@Test
	void modificarEstadoPedido_NoModificaSiUsuarioNull() {
		Optional<Pedido> result = pedidoService.cambiarEstadoPedido(1L, new EstadoDTO(EstadoPedido.RECIBIDO), null);
		
		assertNotNull(result);
		assertEquals(false, result.isPresent());
		
		verify(pedidoRepository, times(1)).findById(1L);
		verify(pedidoRepository, times(0)).save(null);
		verify(logService, times(1)).registra("CAMBIAR ESTADO", "PEDIDO", "1", "N/A", false);	
	}
	
//	@Test
//	void modificarPedido_NoModificaSiUsuarioNoEsAdminNiPropietario() {
//		Pedido pedido = Pedido.builder()
//				.id(1L)
//				.cantidad(5)
//				.estado(EstadoPedido.PREPARANDO)
//				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
//				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
//				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
//				.parada(Parada.builder().nombre("parada1").build())
//				.fecha(LocalDateTime.now())
//				.build();
//		
//		Usuario u2 = new Usuario();
//		u2.setRol(RolUsuario.USUARIO_LINEA);
//		u2.setId(2L); // Hacemos que el usuario que intenta modificar no sea el propietario del pedido
//		
//	
//		Optional<Pedido> result = pedidoService.modificarPedido(pedido, new CustomUserDetails(u2));
//		
//		assertEquals(true, result.isEmpty());
//		
//		verify(pedidoRepository, times(0)).findById(1L);
//		verify(pedidoRepository, times(0)).save(pedido);
//		verify(logService, times(1)).registra("MODIFICAR", "PEDIDO", "N/A", "No autorizado", false);
//	}
//	
//	@Test
//	void modificarPedido_ModificaSiUsuarioEsAdmin() {
//		Pedido pedido = Pedido.builder()
//				.id(1L)
//				.cantidad(5)
//				.estado(EstadoPedido.PREPARANDO)
//				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
//				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
//				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
//				.parada(Parada.builder().nombre("parada1").build())
//				.fecha(LocalDateTime.now())
//				.build();
//		
//		Pedido inicial = new Pedido();
//		BeanUtils.copyProperties(pedido, inicial);
//		
//		Pedido pedidoModificado = new Pedido();
//		BeanUtils.copyProperties(pedido, pedidoModificado);
//		pedidoModificado.setCantidad(10); // Modificamos la cantidad
//		
//		Usuario u2 = new Usuario();
//		u2.setRol(RolUsuario.ADMINISTRADOR);
//		u2.setId(2L); // Hacemos que el usuario que intenta modificar no sea el propietario del pedido
//		
//		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
//		Optional<Pedido> result = pedidoService.modificarPedido(pedidoModificado, new CustomUserDetails(u2));
//
//		
//		assertEquals(true, result.isPresent());
//		assertEquals(1L, result.get().getId());
//		assertEquals(10, result.get().getCantidad());
//		assertEquals("user", result.get().getUsuario().getNombre());
//		assertEquals("Tornillo", result.get().getMaterial().getNombre());
//		
//		verify(pedidoRepository, times(1)).save(pedido);
//		verify(logService, times(1)).registra("MODIFICAR", "PEDIDO", inicial.toString(), result.get().toString(), true);
//	}
//	
//	@Test
//	void modificarPedido_ModificaSiUsuarioEsPropietario() {
//		Pedido pedido = Pedido.builder()
//				.id(1L)
//				.cantidad(5)
//				.estado(EstadoPedido.PREPARANDO)
//				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
//				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
//				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
//				.parada(Parada.builder().nombre("parada1").build())
//				.fecha(LocalDateTime.now())
//				.build();
//		
//		Pedido inicial = new Pedido();
//		BeanUtils.copyProperties(pedido, inicial);
//		
//		Pedido pedidoModificado = new Pedido();
//		BeanUtils.copyProperties(pedido, pedidoModificado);
//		pedidoModificado.setCantidad(10); // Modificamos la cantidad
//				
//		when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
//		Optional<Pedido> result = pedidoService.modificarPedido(pedidoModificado, new CustomUserDetails(pedido.getUsuario()));
//
//		
//		assertEquals(true, result.isPresent());
//		assertEquals(1L, result.get().getId());
//		assertEquals(10, result.get().getCantidad());
//		assertEquals("user", result.get().getUsuario().getNombre());
//		assertEquals("Tornillo", result.get().getMaterial().getNombre());
//		
//		verify(pedidoRepository, times(1)).save(pedido);
//		verify(logService, times(1)).registra("MODIFICAR", "PEDIDO", inicial.toString(), result.get().toString(), true);
//	}
//	
//	@Test
//	void modificarPedido_NoModificaSiNoExistePedido() {
//		Pedido pedido = Pedido.builder()
//				.id(1L)
//				.cantidad(5)
//				.estado(EstadoPedido.PREPARANDO)
//				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
//				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
//				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
//				.parada(Parada.builder().nombre("parada1").build())
//				.fecha(LocalDateTime.now())
//				.build();
//				
//		when(pedidoRepository.findById(1L)).thenReturn(Optional.empty());
//		Optional<Pedido> result = pedidoService.modificarPedido(pedido, new CustomUserDetails(pedido.getUsuario()));
//		
//		assertEquals(true, result.isEmpty());
//		
//		verify(pedidoRepository, times(1)).findById(1L);
//		verify(pedidoRepository, times(0)).save(pedido);
//		verify(logService, times(1)).registra("MODIFICAR", "PEDIDO", "N/A", "N/A", false);
//	}
//	
//	@Test
//	void modificarPedido_NoModificaSiUsuarioNull() {
//		Pedido pedido = Pedido.builder()
//				.id(1L)
//				.cantidad(5)
//				.estado(EstadoPedido.PREPARANDO)
//				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
//				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
//				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
//				.parada(Parada.builder().nombre("parada1").build())
//				.fecha(LocalDateTime.now())
//				.build();
//				
//		Optional<Pedido> result = pedidoService.modificarPedido(pedido, null);
//		
//		assertEquals(true, result.isEmpty());
//		
//		verify(pedidoRepository, times(0)).findById(1L);
//		verify(pedidoRepository, times(0)).save(pedido);
//		verify(logService, times(1)).registra("MODIFICAR", "PEDIDO", "N/A", "N/A", false);
//	}
//	
//	@Test
//	void modificarPedido_NoModificaSiPedidoNull() {
//		Usuario u = Usuario.builder()
//				.id(1L)
//				.rol(RolUsuario.ADMINISTRADOR)
//				.nombre("user")
//				.build();
//		
//		Optional<Pedido> result = pedidoService.modificarPedido(null, new CustomUserDetails(u));
//		
//		assertEquals(true, result.isEmpty());
//		
//		verify(pedidoRepository, times(0)).findById(1L);
//		verify(pedidoRepository, times(0)).save(null);
//		verify(logService, times(1)).registra("MODIFICAR", "PEDIDO", "N/A", "N/A", false);
//	}
//	
//	@Test
//	void modificarPedido_NoModificaSiIdPedidoNull() {
//		Pedido pedido = Pedido.builder()
//				.cantidad(5)
//				.estado(EstadoPedido.PREPARANDO)
//				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
//				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
//				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
//				.parada(Parada.builder().nombre("parada1").build())
//				.fecha(LocalDateTime.now())
//				.build();
//		
//		Usuario u = Usuario.builder()
//				.id(1L)
//				.rol(RolUsuario.ADMINISTRADOR)
//				.nombre("user")
//				.build();
//		
//		Optional<Pedido> result = pedidoService.modificarPedido(pedido, new CustomUserDetails(u));
//		
//		assertEquals(true, result.isEmpty());
//		
//		verify(pedidoRepository, times(0)).findById(null);
//		verify(pedidoRepository, times(0)).save(pedido);
//		verify(logService, times(1)).registra("MODIFICAR", "PEDIDO", "N/A", "N/A", false);
//	}
//	
//	@Test
//	void modificarPedido_NoModificaSiCantidadNoPositiva() {
//		Pedido pedido = Pedido.builder()
//				.id(1L)
//				.cantidad(0)
//				.estado(EstadoPedido.PREPARANDO)
//				.usuario(Usuario.builder().id(1L).rol(RolUsuario.USUARIO_LINEA).nombre("user").build())
//				.material(Material.builder().referencia("t100").nombre("Tornillo").build())
//				.lineaProduccion(LineaProduccion.builder().id(1L).nombre("linea1").build())
//				.parada(Parada.builder().nombre("parada1").build())
//				.fecha(LocalDateTime.now())
//				.build();
//
//		Optional<Pedido> result = pedidoService.modificarPedido(pedido, new CustomUserDetails(pedido.getUsuario()));
//		
//		assertEquals(true, result.isEmpty());
//		
//		verify(pedidoRepository, times(0)).findById(1L);
//		verify(pedidoRepository, times(0)).save(pedido);
//		verify(logService, times(1)).registra("MODIFICAR", "PEDIDO", "N/A", "N/A", false);
//	}
}
