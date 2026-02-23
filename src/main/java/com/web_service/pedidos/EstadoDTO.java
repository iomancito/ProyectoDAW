package com.web_service.pedidos;

import java.io.Serializable;

import jakarta.validation.constraints.NotNull;

public class EstadoDTO implements Serializable{
	
	private static final long serialVersionUID = 1L;
    
	@NotNull
    private EstadoPedido estado;

    public EstadoPedido getEstado() {
        return estado;
    }

    public EstadoDTO(EstadoPedido estado) {
    			this.estado = estado;    			
    }
    
    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }
}
