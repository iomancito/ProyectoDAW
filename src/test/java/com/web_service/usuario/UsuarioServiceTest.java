package com.web_service.usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.web_service.log.LogService;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

	@Mock
	private UsuarioRepository usuarioRepository;

	@Mock
	private LogService logService;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UsuarioServiceImplementation usuarioService;

	@Test
	void testCrearUsuario_deberiaCrearUsuario() {
		Usuario usuario = new Usuario();
		usuario.setNombre("usuario1");
		usuario.setPassword("password1");

		when(usuarioRepository.save(usuario)).thenReturn(usuario);

		Usuario result = usuarioService.nuevoUsuario(usuario);

		assertNotNull(result);
		assertEquals("usuario1", result.getNombre());
		verify(usuarioRepository, times(1)).save(usuario);
		verify(logService, times(1)).registra("CREAR", "USUARIO", "N/A", Usuario.ocultarPassword(result).toString(), true);
	}

	// Duplicado manejado en ExceptionHandler, pero no se captura la excepcion por
	// el @ControllerAdvice
	// @Test
	// void testCrearUsuarioDuplicado_deberiaLanzarExcepcion() {
	// Usuario usuario = new Usuario();
	// usuario.setNombre("usuario1");
	// usuario.setPassword("password1");
	//
	// when(usuarioRepository.save(usuario))
	// .thenThrow(new DataIntegrityViolationException("Duplicate entry"));
	//
	// assertThrows(DataIntegrityViolationException.class,
	// () -> usuarioService.nuevoUsuario(usuario));
	//
	// verify(usuarioRepository, times(1)).save(usuario);
	// verify(logService, times(1)).registra("CREAR", "Duplicado", "N/A", "N/A",
	// false);
	// }

	@Test
	void testEliminarUsuario_deberiaEliminarUsuario() {
		Usuario usuario = new Usuario();
		usuario.setNombre("usuario1");
		usuario.setPassword("password1");
		usuario.setId(1L);

		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

		boolean result = usuarioService.eliminarUsuario(1L);

		assertEquals(true, result);
		verify(usuarioRepository, times(1)).deleteById(1L);
		verify(usuarioRepository, times(1)).findById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "USUARIO", Usuario.ocultarPassword(usuario).toString(), "N/A",
				true);
	}

	@Test
	void testEliminarUsuario_deberiaNoEliminarSiNoExiste() {
		Usuario usuario = new Usuario();
		usuario.setNombre("usuario1");
		usuario.setPassword("password1");
		usuario.setId(1L);

		when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

		boolean result = usuarioService.eliminarUsuario(1L);

		assertEquals(false, result);
		verify(usuarioRepository, times(1)).findById(1L);
		verify(usuarioRepository, times(0)).deleteById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "USUARIO", "N/A", "N/A", false);
	}

	@Test
	void testBuscarPorNombre_deberiaDevolverUsuario() {
		Usuario usuario = new Usuario();
		usuario.setNombre("usuario1");
		usuario.setPassword("password1");
		usuario.setId(1L);
		Usuario usuario2 = new Usuario();
		usuario2.setNombre("usuario2");
		usuario2.setPassword("password2");
		usuario2.setId(1L);

		when(usuarioRepository.findByNombreContainingIgnoreCase("usu")).thenReturn(List.of(usuario, usuario2));

		List<Usuario> result = usuarioService.buscarUsuarioNombre("usu");

		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals("usuario1", result.get(0).getNombre());
		assertEquals("usuario2", result.get(1).getNombre());
		verify(usuarioRepository, times(1)).findByNombreContainingIgnoreCase("usu");
	}

	@Test
	void testListarUsuarios() {
		Usuario usuario = new Usuario();
		usuario.setNombre("usuario1");
		usuario.setPassword("password1");
		usuario.setId(1L);
		Usuario usuario2 = new Usuario();
		usuario2.setNombre("usuario2");
		usuario2.setPassword("password2");
		usuario2.setId(1L);

		when(usuarioRepository.findAll()).thenReturn(List.of(usuario, usuario2));

		List<Usuario> result = usuarioService.listarUsuarios();

		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals("usuario1", result.get(0).getNombre());
		assertEquals("usuario2", result.get(1).getNombre());
		verify(usuarioRepository, times(1)).findAll();
	}

	@Test
	void testModificarUsuario_deberiaModificarSiExiste() {
		Usuario u = new Usuario();
		u.setId(1L);
		u.setNombre("usuario1");
		u.setPassword("password1");
		u.setId(1L);
		Usuario inicial = new Usuario();
		BeanUtils.copyProperties(Usuario.ocultarPassword(u), inicial);
		Usuario um = new Usuario();
		um.setId(1L);
		um.setNombre("usuarioModificado");
		um.setPassword("password1");
		um.setId(1L);

		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));

		Optional<Usuario> result = usuarioService.modificarUsuario(um);

		assertNotNull(result);
		assertEquals("usuarioModificado", result.get().getNombre());
		verify(usuarioRepository, times(1)).findById(1L);
		verify(usuarioRepository, times(1)).save(um);
		verify(logService, times(1)).registra("MODIFICAR", "USUARIO", Usuario.ocultarPassword(inicial).toString(),
				Usuario.ocultarPassword(result.get()).toString(), true);
	}
}
