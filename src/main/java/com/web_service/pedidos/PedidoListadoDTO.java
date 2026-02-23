package com.web_service.pedidos;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoListadoDTO implements Serializable{
	
	private static final long serialVersionUID = 1L;

	private Long usuarioId;
	private Long lineaId;
	private Long paradaId;
	private LocalDateTime desde;
	private LocalDateTime hasta;
}
