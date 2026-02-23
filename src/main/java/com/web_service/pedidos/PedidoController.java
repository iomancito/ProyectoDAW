package com.web_service.pedidos;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.web_service.Utils;
import com.web_service.material.Material;
import com.web_service.material.MaterialService;
import com.web_service.security.CustomUserDetails;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

	private final PedidoService pedidoService;
	private final MaterialService materialService;
	
	@PostMapping
	@PreAuthorize("hasRole('USUARIO_LINEA')")
	public ResponseEntity<?> nuevoPedido(@Valid @RequestBody PedidoRequestDTO dto,
         BindingResult br,
         @AuthenticationPrincipal CustomUserDetails user) {

	    if (br.hasErrors()) {
	        return Utils.obtenerErrores(br);
	    }

        // Crear pedido
        Pedido p = new Pedido();
        p.setId(null);
        p.setCantidad(dto.getCantidad());

        // Resolver material en el servicio/repositorio
        Material material;
        Optional<Material> materialOpt = materialService.findById(dto.getMaterialId());
        if(materialOpt.isPresent()) {material = materialOpt.get();}
        		else {return ResponseEntity.status(HttpStatus.NOT_FOUND).body("{error:Material no encontrado}");}
        
        p.setMaterial(material);

        p.setLineaProduccion(user.getLineaAsignada());
        p.setParada(user.getLineaAsignada().getParada());
        p.setUsuario(user.getUsuario());
        p.setEstado(EstadoPedido.SOLICITADO);

        Pedido pedidoGuardado = pedidoService.nuevoPedidos(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoGuardado);

	}

	
	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('USUARIO_LINEA', 'ADMINISTRADOR')")
	public ResponseEntity<?> eliminarPedido(
	        @PathVariable String id,
	        @AuthenticationPrincipal CustomUserDetails user) {
	
        if (pedidoService.eliminarPedido(Long.valueOf(id), user)) {
	        return ResponseEntity.noContent().build();
	        }
        else {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("{error: Pedido no encontrado}");
	    }
	}
	
	@PostMapping("/buscar")
	public Iterable<Pedido> listarPedidosFiltros(@RequestBody PedidoListadoDTO pedido){
		return pedidoService.listarPedidosFiltros(pedido.getUsuarioId(), pedido.getParadaId(), pedido.getLineaId(), pedido.getDesde(), pedido.getHasta());
	}
	
	@GetMapping("/usuario")
	@PreAuthorize("hasRole('USUARIO_LINEA')")
	public Iterable<Pedido>listarPedidosUsuario(@AuthenticationPrincipal CustomUserDetails user){
		return pedidoService.listarPedidosUsuario(user.getUsuario());
	}
	
	@PostMapping("/almacen")
	@PreAuthorize("hasRole('USUARIO_ALMACEN')")
	public Iterable<Pedido> listarPedidosAlmacen(@RequestBody PedidoListadoDTO pedido){
		return pedidoService.listarPedidosAlmacen(pedido.getUsuarioId(), pedido.getParadaId(), pedido.getLineaId(), pedido.getDesde(), pedido.getHasta());
	}
	
	@PutMapping("/{id}/estado")
	public ResponseEntity<?> actualizarEstado(
	        @PathVariable Long id,
	        @Valid @RequestBody EstadoDTO dto,
	        @AuthenticationPrincipal CustomUserDetails user) {

	    Optional<Pedido> pedidoOpt = pedidoService.findById(id);
	    if (pedidoOpt.isEmpty()) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Pedido no encontrado"));
	    }

	    Pedido pedido = pedidoOpt.get();

	    // Verificación de permisos
	    boolean esLinea = user.getAuthorities().stream()
	            .anyMatch(a -> a.getAuthority().equals("ROLE_USUARIO_LINEA"));
	    boolean esAlmacen = user.getAuthorities().stream()
	            .anyMatch(a -> a.getAuthority().equals("ROLE_USUARIO_ALMACEN"));
	    boolean esAdmin = user.getAuthorities().stream()
	            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));

	    if (esLinea) {
	        // Usuario de línea solo puede modificar pedidos de su propia línea y solo a estado RECIBIDO
	        if (!pedido.getLineaProduccion().getId().equals(user.getLineaAsignada().getId()) || dto.getEstado() != EstadoPedido.RECIBIDO) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No tiene permiso para modificar este pedido");
	        }
	        // Almacén no puede modificar pedidos a estado RECIBIDO y que no se encuentren ya en estado RECIBIDO
	        // Administrador puede modificar cualquier pedido
	    } else if (!((esAlmacen && dto.getEstado()!=EstadoPedido.RECIBIDO && pedido.getEstado() != EstadoPedido.RECIBIDO) || esAdmin)) {
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No tiene permiso para modificar pedidos");
	    }

	    // Actualizar estado
	    Optional<Pedido> actualizado = pedidoService.cambiarEstadoPedido(pedido.getId(), dto, user);

	    return ResponseEntity.ok(actualizado.get());
	}

}
