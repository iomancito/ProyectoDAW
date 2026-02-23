package com.web_service.lineaProduccion;

import java.util.Optional;

public interface LineaProduccionService {

	public LineaProduccion nuevaLineaProduccion(LineaProduccion lp);
	
	public boolean eliminarLineaProduccion(Long id);
	
	public Iterable<LineaProduccion> buscarLineaProduccionNombre(String nombre);
	
	public Iterable<LineaProduccion> buscarLineaProduccionNombreParada(String nombre);
	
	public Iterable<LineaProduccion> buscarLineaProduccionNombreNave(String nombre);
	
	public Optional<LineaProduccion> modificarLineaProduccion(LineaProduccion linea);
	
	public Iterable<LineaProduccion> listarLineasProduccion();
}
