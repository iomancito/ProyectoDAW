package com.web_service.usuario;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.web_service.log.LogService;

import lombok.RequiredArgsConstructor;

/**
 * Clase que implementa el servicio UsuarioService.
 *
 * <p>
 * Los métodos definidos en {@link UsuarioService} son implementados aquí.
 * </p>
 * <p>
 * Adicionalmente guarda registro de la operación en tabla log
 * </p>
 *
 * @author Rubén Lahoz Sáncehz
 * @version 1.0, 2025-08-22
 *
 */
@Service
@Transactional
@RequiredArgsConstructor
public class UsuarioServiceImplementation implements UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;
	private final LogService logService;

	/**
	 * Método para la creación de un {@link Usuario}
	 *
	 * @param usuario, objeto de tipo {@link Usuario}
	 * @return el objeto {@link Usuario} guardado en la base de datos
	 * @exception {@link DataIntegrityViolationException} en caso de elemnto
	 *                   duplicado
	 */
	@Override
	public Usuario nuevoUsuario(Usuario usuario) {
		usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
		Usuario u = usuarioRepository.save(usuario); // guarda en base de datos
		// registro
		logService.registra("CREAR", "USUARIO", "N/A", Usuario.ocultarPassword(u).toString(), true);
		return u;
	}

	/**
	 * Método para la eliminicación de un {@link Usuario} dado un id
	 *
	 * @param id, el id del {@link Usuario} a eliminar de la base de datos
	 * @return true en caso de eliminación completada, false en caso contrario
	 *
	 */
	@Override
	public boolean eliminarUsuario(Long id) {
		Optional<Usuario> opU = usuarioRepository.findById(id);

		if (opU.isPresent()) {
			usuarioRepository.deleteById(id);
			// registro
			logService.registra("ELIMINAR", "USUARIO", Usuario.ocultarPassword(opU.get()).toString(), "N/A", true);
			return true;
		}
		logService.registra("ELIMINAR", "USUARIO", "N/A", "N/A", false);
		return false;
	}

	/**
	 * Método para buscar un {@link Usuario} por nombre
	 *
	 * @param nombre, cadena de caracteres a buscar en la columna nombre
	 * @return lista de usuarios con coincidencia parcial o total en el nombre
	 *
	 */
	@Override
	@Transactional(readOnly = true)
	public List<Usuario> buscarUsuarioNombre(String nombre) {

		List<Usuario> lista = usuarioRepository.findByNombreContainingIgnoreCase(nombre);

		// String ids = lista.stream()
		// .map(u -> "'" + u.getId() + "'")
		// .reduce((a, b) -> a + ", " + b)
		// .orElse("N/A");

		// logService.registra("LISTAR POR NOMBRE", "USUARIO", "N/A", ids, true);
		return lista;
	}

	/**
	 * Método para buscar un {@link Usuario} por email
	 *
	 * @param email, cadena de caracteres a buscar en la columna email
	 * @return lista de usuarios con coincidencia parcial o total en el email
	 *
	 */
	@Override
	@Transactional(readOnly = true)
	public List<Usuario> buscarUsuarioEmail(String email) {

		List<Usuario> lista = usuarioRepository.findByEmailContainingIgnoreCase(email);

		// String ids = lista.stream()
		// .map(u -> "'" + u.getId() + "'")
		// .collect(Collectors.joining(",", "usuario=", ""));
		//
		// logService.registra("LISTAR POR MAIL", "USUARIO", "N/A", ids, true);
		return lista;
	}

	/**
	 * Método para la modificación de un {@link Usuario}
	 *
	 * @param usuario, datos de {@link Usuario} para modificar
	 * @return devuelve un {@link Optional<Usuario>} con el Usuario actualizado
	 *         o vacío si la operación no se completó
	 *
	 */
	@Override
	public Optional<Usuario> modificarUsuario(Usuario usuario) {
		Optional<Usuario> tmpUsuario = usuarioRepository.findById(usuario.getId());
		if (tmpUsuario.isPresent()) {
			Usuario inicial = Usuario.ocultarPassword(tmpUsuario.get());

			String nuevaPassword = usuario.getPassword();
			String actualPassword = tmpUsuario.get().getPassword();
			if (nuevaPassword != null && !passwordEncoder.matches(nuevaPassword, actualPassword)) {
				usuario.setPassword(passwordEncoder.encode(nuevaPassword));
			} else {
				usuario.setPassword(actualPassword);
			}
			BeanUtils.copyProperties(usuario, tmpUsuario.get(), "fechaCreacion");
			usuarioRepository.save(tmpUsuario.get());

			Usuario modificado = Usuario.ocultarPassword(tmpUsuario.get());
			logService.registra("MODIFICAR", "USUARIO", inicial.toString(), modificado.toString(), true);
		} else {
			logService.registra("MODIFICAR", "USUARIO", usuario.toString(), "N/A", false);
		}
		return tmpUsuario;
	}

	/**
	 * Listado de todos los usuarios
	 *
	 * @return lista de {@link Usuario} en la base de datos
	 */
	@Override
	@Transactional(readOnly = true)
	public List<Usuario> listarUsuarios() {

		List<Usuario> lista = usuarioRepository.findAll();

		// String ids = lista.stream()
		// .map(u -> "'" + u.getId() + "'")
		// .reduce((a,b) -> a + "," + b)
		// .orElse("N/A");
		// logService.registra("LISTAR", "USUARIO", "N/A", ids, true);
		return lista;
	}
	
	

}
