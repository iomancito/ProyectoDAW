package com.web_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)  
public class WebSecurityConfig {
	
	private final CustomAuthenticationSuccessHandler successHandler;

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(csrf -> csrf.disable())
			//Configuración provisional para pruebas
//			.authorizeHttpRequests((requests) -> requests
//				.anyRequest().permitAll())
			// Configuración de seguridad original
			.authorizeHttpRequests((requests) -> requests
				.requestMatchers("/", "/login", "/css/**", "/js/**").permitAll()
				.requestMatchers("/swagger-ui/**", "/admin/**").hasRole("ADMINISTRADOR")
				.requestMatchers("/almacen").hasAnyRole("USUARIO_ALMACEN", "ADMINISTRADOR")
				.requestMatchers("/linea").hasAnyRole("USUARIO_LINEA", "ADMINISTRADOR")
				.anyRequest().authenticated())
			.formLogin((form) -> form
				.loginPage("/login")
				.successHandler(successHandler)
				.permitAll()
			)
			.logout((logout) -> logout
					.logoutSuccessUrl("/")
					.permitAll())
			.exceptionHandling(ex -> ex
					.authenticationEntryPoint((request, response, authException) ->
			        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No autorizado"))
			    .accessDeniedHandler((request, response, accessDeniedException) ->
			        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado"))
			        .accessDeniedPage("/error/403")) // ruta personalizada para 403
			.sessionManagement(session -> session
					.maximumSessions(1)
					.maxSessionsPreventsLogin(false) // permite cerrar sesión anterior
					.expiredUrl("/login")
			    );
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
	    return new BCryptPasswordEncoder();
	}
	
//	@Bean
//	public UserDetailsService userDetailsService() {
//		UserDetails user =
//			 User.withDefaultPasswordEncoder()
//				.username("user")
//				.password("user123")
//				.roles("USER")
//				.build();
//
//		return new InMemoryUserDetailsManager(user);
//	}
	
}