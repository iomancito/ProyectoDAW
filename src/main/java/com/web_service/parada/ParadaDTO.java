package com.web_service.parada;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data

public class ParadaDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;

	private Long id;
	private String nombre;

	public static ParadaDTO fromEntity(Parada parada) {
		if (parada == null) {
			return null;
		}
		return ParadaDTO.builder()
				.id(parada.getId())
				.nombre(parada.getNombre())
				.build();
	}
}
