package com.web_service.pedidos;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PedidoRequestDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;

	@NotNull(message = "Id material necesario.")
	private Long materialId;
	
	@Min(value = 1, message = "El pedido mínimo es 1.")
	@Max(value = 11, message = "El pedido máximo es 11.")
	@Column(columnDefinition = "int default 1")
	private int cantidad = 1;
}
