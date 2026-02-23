package com.web_service.usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {

	/** definición de nuevo usuario*/
	public Usuario nuevoUsuario(Usuario usuario);
	
	public boolean eliminarUsuario(Long id);
	
	public List<Usuario> buscarUsuarioNombre(String nombre);
	
	public List<Usuario> buscarUsuarioEmail(String email);
	
	public Optional<Usuario> modificarUsuario(Usuario usuario);
	
	public List<Usuario> listarUsuarios();
	
}
