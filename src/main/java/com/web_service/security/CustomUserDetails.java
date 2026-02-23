package com.web_service.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.web_service.lineaProduccion.LineaProduccion;
import com.web_service.usuario.Usuario;

public class CustomUserDetails implements UserDetails{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final Usuario usuario;
	
	public CustomUserDetails(Usuario u) {
		usuario = u;
	}
	
	public Usuario getUsuario() {
		return usuario;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(() -> "ROLE_" + usuario.getRol().name());
	}

	@Override
	public String getPassword() {
		return usuario.getPassword();
	}

	@Override
	public String getUsername() {
		return usuario.getNombre();
	}
	
    public String getEmail() { return usuario.getEmail(); }
    public String getRol() { return usuario.getRol().name(); }
    public boolean isAdmin() { return usuario.isAdmin(); }
    public boolean isUsuarioLinea() { return usuario.isUsuarioLinea(); }
    public boolean isUsuarioAlmacen() { return usuario.isUsuarioAlmacen(); }
    public Long getId() { return usuario.getId(); }
    
    public LineaProduccion getLineaAsignada() { return usuario.getLineaAsignada(); }
    
	// Métodos de control de cuenta
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
