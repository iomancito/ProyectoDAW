package com.web_service.nave;

import java.util.Optional;

public interface NaveService {

	public Nave nuevaNave(Nave nave);
	
	public boolean eliminarNave(Long id);
	
	public Optional<Nave> buscarNaveNombre(String nombre);
	
	public Optional<Nave> modificarNave(Nave nave);
	
	public Iterable<Nave> listarNaves();
}
