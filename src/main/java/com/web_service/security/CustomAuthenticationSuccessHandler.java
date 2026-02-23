package com.web_service.security;

import java.io.IOException;
import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			org.springframework.security.core.Authentication authentication) throws IOException, ServletException {

        // Obtener roles del usuario autenticado
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        String redirectUrl = "/"; // fallback

        for (GrantedAuthority authority : authorities) {
            String role = authority.getAuthority();

            if (role.equals("ROLE_ADMINISTRADOR")) {
                redirectUrl = "/admin/usuarios";
                break;
            } else if (role.equals("ROLE_USUARIO_LINEA")) {
                redirectUrl = "/linea";
                break;
            } else if (role.equals("ROLE_USUARIO_ALMACEN")) {
                redirectUrl = "/almacen";
                break;
            }
        }

        response.sendRedirect(redirectUrl);
    }
}
