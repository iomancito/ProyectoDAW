package com.web_service.pedidos;

import java.time.LocalDateTime;

public record PedidoFiltro(
	    Long usuarioId,
	    Long paradaId,
	    Long lineaId,
	    LocalDateTime desde,
	    LocalDateTime hasta,
	    boolean noRecibidos
	) {
	    @Override
	    public String toString() {
	        return "Filtros: " +
	            (usuarioId != null ? "usuario=" + usuarioId + ", " : "") +
	            (paradaId != null ? "parada=" + paradaId + ", " : "") +
	            (lineaId != null ? "linea=" + lineaId + ", " : "") +
	            (desde != null ? "desde=" + desde + ", " : "") +
	            (hasta != null ? "hasta=" + hasta + ", " : "") +
	            (noRecibidos ? "noRecibidos" : "");
	    }
	}