package com.web_service.pedidos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.web_service.log.LogService;
import com.web_service.parada.Parada;
import com.web_service.security.CustomUserDetails;
import com.web_service.usuario.Usuario;

import lombok.RequiredArgsConstructor;


/**
 * Clase que implementa el servicio PedidoService.
 * 
 * <p>Los métodos definidos en {@link PedidoService} son implementados aquí.</p>
 * <p>Adicionalmente guarda registro de la operación en tabla log</p>
 * 
 * @author Rubén Lahoz Sáncehz
 * @version 1.0, 2025-08-22
 * 
 */

@Service
@Transactional
@RequiredArgsConstructor
public class PedidoServicieImplementation implements PedidoService{

	private final LogService logService;
	private final PedidoRepository pedidoRepository;
	
	/**
	 * Método para la creación de un {@link Pedido}
	 * 
	 *  @param usuario, objeto de tipo {@link Pedido}
	 *  @return el objeto {@link Pedido} guardado en la base de datos
	 *  @exception {@link DataIntegrityViolationException} en caso de elemnto duplicado
	 */
	@Override
	public Pedido nuevoPedidos(Pedido pedido) {
		if(pedido == null || (pedido.getCantidad()!=null && (pedido.getCantidad() <= 0 || pedido.getCantidad() > 11)) 
				|| pedido.getMaterial() == null
				|| pedido.getLineaProduccion() == null
				|| pedido.getParada() == null
				|| pedido.getUserId() == null
				) {
			logService.registra("CREAR", "PEDIDO", "N/A", "N/A", false);
			return null;
		}
		
		try {
			Pedido p = pedidoRepository.save(pedido);
			logService.registra("CREAR", "PEDIDO", "N/A", p.toString(), true);
			return p;
		}catch(DataIntegrityViolationException e) {
			logService.registra("CREAR", "PEDIDO", "N/A", e.getMessage(), false);
			throw e;
		}

	}

	/**
	 * Método para la eliminicación de un {@link Pedido} dado un id
	 * 
	 * @param id, el id del {@link Pedido} a eliminar de la base de datos
	 * @return true en caso de eliminación completada, false en caso contrario
	 * 
	 */
	@Override
	public boolean eliminarPedido(Long id, CustomUserDetails user) {
		Optional<Pedido> p = pedidoRepository.findById(id);
		if(p.isPresent()) {
			//solo puede eliminar un pedido el admin o el usuario que lo creó
			if(p.get().puedeBorrarPedido(user.getUsuario())) {pedidoRepository.deleteById(id);
			logService.registra("ELIMINAR", "PEDIDO", id.toString(), "N/A", true);
			return true;
			//no autorizado
			} else {
				logService.registra("ELIMINAR", "PEDIDO", id.toString(), "No autorizado", false);
				return false;
			}
		}	
		//no existe
		logService.registra("ELIMINAR", "PEDIDO", id.toString(), "N/A", false);
		return false;
	}

	/**
	 * Método para la modificación de un {@link Pedido} 
	 * 
	 * @param usuario, datos de {@link Pedido} para modificar
	 * @return devuelve un {@link Optional<Pedido>} con el Usuario actualizado
	 * o vacío si la operación no se completó
	 * 
	 */
//		@Override	
//		public Optional<Pedido> modificarPedido(Pedido pedido, CustomUserDetails user) {
//			if(user == null ||  pedido == null || pedido.getId() == null || (pedido.getCantidad()!=null && pedido.getCantidad() <= 0) ) {
//				logService.registra("MODIFICAR", "PEDIDO", "N/A", "N/A", false);
//				return Optional.empty();
//			}
////			//solo puede modificar un pedido el admin o el usuario que lo creó
////			if(!user.isAdmin()
////					|| !(user.isUsuarioLinea() && pedido.getUserId().equals(user.getId()) )
////			) {
////				logService.registra("MODIFICAR", "PEDIDO", "N/A", "No autorizado", false);
////				return Optional.empty();
////			}
//			Optional<Pedido> fetch = pedidoRepository.findById(pedido.getId());
//			Pedido p = fetch.orElse(null);
//			if(p!=null) {
//				//guardamos una copia del pedido inicial para el log
//				Pedido inicial = new Pedido();
//				BeanUtils.copyProperties(p, inicial);
//				//copiamos las propiedades del pedido modificado
//				BeanUtils.copyProperties(pedido, p);
//				pedidoRepository.save(pedido);
//				logService.registra("MODIFICAR", "PEDIDO", inicial.toString(), p.toString(), true);
//			} else {
//				logService.registra("MODIFICAR", "PEDIDO", "N/A", "N/A", false);
//				return Optional.empty();
//			}
//			return Optional.of(p);
//		}

	/**
	 * Listado de todos los pedidos
	 * 
	 * @return lista de {@link Pedido} en la base de datos
	 */
	@Override
	@Transactional(readOnly = true)
	public Iterable<Pedido> listarPedidos(){
		List<Pedido> lista = pedidoRepository.findAll();
		return lista;
	}
	
	@Override
	@Transactional(readOnly = true)
	public Iterable<Pedido> listarPedidosFiltros(Long usuarioId, Long paradaId, Long lineaId, LocalDateTime desde,
			LocalDateTime hasta) {
		//PedidoFiltro filtro = new PedidoFiltro(usuarioId, paradaId, lineaId, desde, hasta, false);
	    Specification<Pedido> spec = Specification.allOf(
	            PedidoSpecifications.conUsuario(usuarioId),
	            PedidoSpecifications.conParada(paradaId),
	            PedidoSpecifications.conLinea(lineaId),
	            PedidoSpecifications.entreFechas(desde, hasta)
	        );
	    List<Pedido> lista = pedidoRepository.findAll(spec);
		return lista;
	}
	
	/**
	 * Listado de todos los pedidos por usuario en las últimas 72 horas
	 * 
	 * @return lista de {@link Pedido} en la base de datos
	 */
	@Override
	@Transactional(readOnly = true)
	public Iterable<Pedido> listarPedidosUsuario(Usuario u) {
		List<Pedido> lista = listarPedidosAlmacen(u.getId(), null, null, LocalDateTime.now().minusHours(72), null);
		return lista;
	}

	/**
	 * Listado de todos los pedidos por usuario, parada, línea y rango de fechas que no han sido recibidos
	 * @param usuarioId, id del {@link Usuario} que realiza el pedido
	 * @param paradaId, id de la {@link Parada} del pedido
	 * @param lineaId, id de la {@link Linea} que realiza el pedido
	 * @param desde, fecha inicial del rango de fechas
	 * @param hasta, fecha final del rango de fechas	 	
	 * @return lista de {@link Pedido} en la base de datos
	 */
	@Override
	@Transactional(readOnly = true)
	public List<Pedido> listarPedidosAlmacen(Long usuarioId, Long paradaId, Long lineaId, LocalDateTime desde,
			LocalDateTime hasta) {
		//PedidoFiltro filtro = new PedidoFiltro(usuarioId, paradaId, lineaId, desde, hasta, true);
		Specification<Pedido> spec = Specification.allOf(
	            PedidoSpecifications.conUsuario(usuarioId),
	            PedidoSpecifications.conParada(paradaId),
	            PedidoSpecifications.conLinea(lineaId),
	            PedidoSpecifications.entreFechas(desde, hasta),
	            PedidoSpecifications.noRecibidos()
	    );
		List<Pedido> lista = pedidoRepository.findAll(spec);
	    return lista;
	}

	/**
	 * Método para buscar un {@link Pedido} por id
	 *
	 *@param id, identificador del {@link Pedido}
	 *@return devuelve un {@link Optional<Pedido>} si existe el id o vacío en caso contrario
	 *
	 */
	@Override
	@Transactional(readOnly = true)
	public Optional<Pedido> findById(Long id) {
		Optional<Pedido> pedido = pedidoRepository.findById(id);
		//logService.registra("BUSCAR POR ID", "PEDIDO", id.toString(), pedido.isPresent() ? pedido.get().toString() : "N/A", pedido.isPresent());
		return pedido;
	}

	@Override
	public Optional<Pedido> cambiarEstadoPedido(Long id, EstadoDTO estado, CustomUserDetails user) {
		Optional<Pedido> pedidoOpt = Optional.empty();
		pedidoOpt = pedidoRepository.findById(id);
		if(pedidoOpt.isEmpty() || pedidoOpt.get().getEstado() == estado.getEstado() || estado.getEstado() == null || user == null) {
			//no hay cambio
			logService.registra("CAMBIAR ESTADO", "PEDIDO", id.toString(), "N/A", false);
			return pedidoOpt;
		}

		Pedido inicial = new Pedido();
		switch(user.getRol().toString()) {
		//case "ADMINISTRADOR":
		case "ADMINISTRADOR":
			//cualquier estado
			if(pedidoOpt.isPresent() && estado.getEstado() != null) {
				BeanUtils.copyProperties(pedidoOpt.get(), inicial);
				pedidoOpt.get().setEstado(estado.getEstado());
				pedidoRepository.save(pedidoOpt.get());
				logService.registra("CAMBIAR ESTADO", "PEDIDO", inicial.toString(), pedidoOpt.get().toString(), true);
				break;
			}
			logService.registra("CAMBIAR ESTADO", "PEDIDO", id.toString(), "N/A", false);
			break;
		//case USUARIO_LINEA:
		case "USUARIO_LINEA":
			//solo puede modificar de enviando a recibido
			if(estado.getEstado() == EstadoPedido.RECIBIDO) {
				if(pedidoOpt.isPresent() && pedidoOpt.get().getEstado() == EstadoPedido.ENVIADO) {
					BeanUtils.copyProperties(pedidoOpt.get(), inicial);
					pedidoOpt.get().setEstado(estado.getEstado());
					pedidoRepository.save(pedidoOpt.get());
					logService.registra("CAMBIAR ESTADO", "PEDIDO", inicial.toString(), pedidoOpt.get().toString(), true);
					break;
				} 
			}
			logService.registra("CAMBIAR ESTADO", "PEDIDO", id.toString(), "N/A", false);
			break;
		//case "USUARIO_ALMACEN":
		case "USUARIO_ALMACEN":
			//no puede cambiar el estado a recibido
			if(estado.getEstado() != EstadoPedido.RECIBIDO && estado.getEstado() != null) {
				if(pedidoOpt.isPresent() && pedidoOpt.get().getEstado() != EstadoPedido.RECIBIDO) {
					BeanUtils.copyProperties(pedidoOpt.get(), inicial);
					pedidoOpt.get().setEstado(estado.getEstado());
					pedidoRepository.save(pedidoOpt.get());
					logService.registra("CAMBIAR ESTADO", "PEDIDO", inicial.toString(), pedidoOpt.get().toString(), true);
					break;
				} 
			}
			logService.registra("CAMBIAR ESTADO", "PEDIDO", id.toString(), "N/A", false);
			break;
		}
		return pedidoOpt;
	}
}
