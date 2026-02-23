package com.web_service.parada;

import java.util.List;
import java.util.Optional;

public interface ParadaService {

	public Parada nuevaParada(Parada parada);
	
	public boolean eliminarParada(Long id);
	
	public List<Parada> buscarParadaNombre(String nombre);
	
	public Optional<Parada> modificarParada(Parada parada);
	
	public List<Parada> listarParadas();
	
}
