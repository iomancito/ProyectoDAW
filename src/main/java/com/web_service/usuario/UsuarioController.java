package com.web_service.usuario;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.web_service.Utils;
import com.web_service.usuario.UsuarioValidationGroups.CrearUsuario;
import com.web_service.usuario.UsuarioValidationGroups.ModificarUsuario;

import lombok.RequiredArgsConstructor;

@RequestMapping("/api/usuario")
@RestController
@RequiredArgsConstructor
public class UsuarioController {

	private final UsuarioService usuarioService;

	@PostMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> nuevoUsuario(@Validated({ CrearUsuario.class }) @RequestBody Usuario u, BindingResult br) {

		u.setId(null);
		ResponseEntity<?> response = null;
		Usuario user = null;

		if (br.hasErrors())
			response = Utils.obtenerErrores(br);
		else {
			user = usuarioService.nuevoUsuario(u);
			response = ResponseEntity.status(HttpStatus.CREATED).body(user);
		}
		return response;
	}

	@DeleteMapping({"/",""})
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> eliminarUsuarioSinId() {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Elemento no encontrado.");
	}
	
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> eliminarUsuario(@PathVariable String id) {
		if (usuarioService.eliminarUsuario(Long.valueOf(id)))
			return ResponseEntity.status(HttpStatus.OK).body("Elemento usuario eliminado.");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Elemento no encontrado.");
	}

	@PutMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> modificarUsuario(@Validated({ ModificarUsuario.class }) @RequestBody Usuario u,
			BindingResult br) {

		ResponseEntity<?> response = null;

		if (br.hasErrors())
			response = Utils.obtenerErrores(br);
		else {
			Optional<Usuario> ou = usuarioService.modificarUsuario(u);
			if (ou.isEmpty())
				response = ResponseEntity.status(HttpStatus.NOT_FOUND).body("Elemento no encontrado.");
			else
				response = ResponseEntity.status(HttpStatus.OK).body(ou.get());
		}
		return response;
	}

	@GetMapping
	public List<Usuario> listarUsuarios() {
		return usuarioService.listarUsuarios();
	}

	@GetMapping("/nombre/{nombre}")
	public List<Usuario> listarUsuariosNombre(@PathVariable String nombre) {
		return usuarioService.buscarUsuarioNombre(nombre);
	}
	
	@GetMapping({"/nombre", "nombre/"})
	public List<Usuario> listarUsuariosSinNombre() {
		return List.of();
	}

	@GetMapping("/email/{email}")
	public List<Usuario> listarUsuariosEmail(@PathVariable String email) {
		return usuarioService.buscarUsuarioEmail(email);
	}
	
	@GetMapping({"/email", "email/"})
	public List<Usuario> listarUsuariosSinEmail() {
		return List.of();
	}
}
