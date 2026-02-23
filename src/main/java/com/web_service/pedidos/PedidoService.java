package com.web_service.pedidos;

import java.time.LocalDateTime;
import java.util.Optional;

import com.web_service.security.CustomUserDetails;
import com.web_service.usuario.Usuario;

public interface PedidoService {

	public Pedido nuevoPedidos(Pedido pedido);
	
	public boolean eliminarPedido(Long id, CustomUserDetails user);
	
	//public Optional<Pedido> modificarPedido(Pedido pedido, CustomUserDetails user);
	
	public Optional<Pedido> cambiarEstadoPedido(Long id, EstadoDTO estado, CustomUserDetails user);
	
	public Iterable<Pedido> listarPedidos();
	
	public Iterable<Pedido> listarPedidosFiltros(Long usuarioId, Long paradaId, Long lineaId, LocalDateTime desde, LocalDateTime hasta);
	
	public Iterable<Pedido> listarPedidosUsuario(Usuario u);
	
	public Iterable<Pedido> listarPedidosAlmacen(Long usuarioId, Long paradaId, Long lineaId, LocalDateTime desde, LocalDateTime hasta);
	
	public Optional<Pedido> findById(Long id);
}