package com.web_service.log;

import java.net.Inet4Address;
import java.net.InetAddress;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.web_service.security.CustomUserDetails;
import com.web_service.usuario.RolUsuario;
import com.web_service.usuario.Usuario;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class LogServiceImplementation implements LogService{
	private final LogRepository logRepository;
	@Override
	public LogEntity registra(String accion, String recurso, String estadoInicial, String estadoFinal, boolean resultado) {

		//Recuperar datos del usuario registrado		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		CustomUserDetails userDetails;
		
		String ip = null;
		
		if (auth != null) {
	        Object principal = auth.getPrincipal();
	        if (principal instanceof CustomUserDetails cud) {
	            userDetails = cud;
	        } else {
	            // usuario anónimo u otro tipo
	            userDetails = new CustomUserDetails(
	                Usuario.builder().email("ANONIMO").rol(RolUsuario.ADMINISTRADOR).build()
	            );
	        }

	        if (auth.getDetails() instanceof WebAuthenticationDetails details) {
	            ip = details.getRemoteAddress();
	            try {
	                InetAddress inet = Inet4Address.getByName(ip);
	                ip = inet.getHostAddress();
	            } catch (Exception ignored) {}
	        }
	    } else {
	        // sin autenticación alguna
	        userDetails = new CustomUserDetails(
	            Usuario.builder().email("ANONIMO").rol(RolUsuario.ADMINISTRADOR).build()
	        );
	    }
		
		//prepara el log o registro
		LogEntity log = new LogEntity(
				userDetails.getUsername(),
				userDetails.getRol(),
				ip,
				accion,
				recurso,
				estadoInicial,
				estadoFinal,
				resultado);
		return logRepository.save(log);
	}
}
