package com.web_service.lineaProduccion;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.web_service.log.LogService;

import lombok.RequiredArgsConstructor;

/**
 * Clase que implementa el servicio LineaProduccionService.
 *
 * <p>
 * Los métodos definidos en {@link LineaService} son implementados aquí.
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
public class LineaProduccionServiceImplementation implements LineaProduccionService {

	private final LineaProduccionRepository lineaProduccionRepository;
	private final LogService logService;

	/**
	 * Método para la creación de una {@link LineaProduccion}
	 *
	 * @param usuario, objeto de tipo {@link LineaProduccion}
	 * @return el objeto {@link LineaProduccion} guardado en la base de datos
	 * @exception {@link DataIntegrityViolationException} en caso de elemnto
	 *                   duplicado
	 */
	@Override
	public LineaProduccion nuevaLineaProduccion(LineaProduccion lp) {
		LineaProduccion linea = null;
		try {
			linea = lineaProduccionRepository.save(lp);
			logService.registra("CREAR", "LINEA_PRODUCCION", "N/A", linea.toString(), true);
		} catch (DataIntegrityViolationException e) {
			logService.registra("CREAR", "LINEA_PRODUCCION", e.getMessage(), lp.toString(), false);
			throw e;
		}
		return linea;
	}

	/**
	 * Método para la eliminicación de una {@link LineaProduccion} dado un id
	 *
	 * @param id, el id del {@link LineaProduccion} a eliminar de la base de datos
	 * @return true en caso de eliminación completada, false en caso contrario
	 *
	 */

	@Override
	public boolean eliminarLineaProduccion(Long id) {
		Optional<LineaProduccion> tmpLinea = lineaProduccionRepository.findById(id);
		if (tmpLinea.isPresent()) {
			lineaProduccionRepository.deleteById(id);
			logService.registra("ELIMINAR", "LINEA_PRODUCCION", tmpLinea.get().toString(), "N/A", true);
			return true;
		}
		logService.registra("ELIMINAR", "LINEA_PRODUCCION", "N/A", "N/A", false);
		return false;
	}

	/**
	 * Método para la modificación de una {@link LineaProduccion}
	 *
	 * @param linea, datos de {@link LineaProduccion} para modificar
	 * @return devuelve un {@link Optional<LineaProduccion>} con el Usuario
	 *         actualizado
	 *         o vacío si la operación no se completó
	 *
	 */
	@Override
	public Optional<LineaProduccion> modificarLineaProduccion(LineaProduccion linea) {
		Optional<LineaProduccion> tmpLinea = lineaProduccionRepository.findById(linea.getId());

		if (tmpLinea.isPresent()) {
			LineaProduccion inicial = new LineaProduccion();
			BeanUtils.copyProperties(tmpLinea.get(), inicial);
			BeanUtils.copyProperties(linea, tmpLinea.get(), "id");
			// lineaProduccionRepository.save(tmpLinea.get());
			logService.registra("MODIFICAR", "LINEA_PRODUCCION", inicial.toString(), tmpLinea.get().toString(), true);
		} else {
			logService.registra("MODIFICAR", "LINEA_PRODUCCION", "N/A", "No encontrado", false);
		}
		return tmpLinea;
	}

	/**
	 * Método para listar todas las {@link LineaProduccion}
	 *
	 * @return lista de {@link LineaProduccion} en la base de datos
	 *
	 */
	@Override
	@Transactional(readOnly = true)
	public List<LineaProduccion> listarLineasProduccion() {
		List<LineaProduccion> lista = (List<LineaProduccion>) lineaProduccionRepository.findAll();
		// String ids = lista.stream()
		// .map(lp -> "'" + lp.getId() + "'")
		// .reduce((a, b) -> a + ", " + b)
		// .orElse("N/A");
		// logService.registra("LISTAR", "LINEA_PRODUCCION", "N/A", ids, true);
		return lista;
	}

	/**
	 * Método para buscar una {@link LineaProduccion} por nombre
	 *
	 * @param nombre, cadena de caracteres a buscar en la columna nombre
	 * @return lista de lineas de producción con coincidencia parcial o total en el
	 *         nombre
	 *
	 */
	@Override
	@Transactional(readOnly = true)
	public List<LineaProduccion> buscarLineaProduccionNombre(String nombre) {
		List<LineaProduccion> lista = (List<LineaProduccion>) lineaProduccionRepository
				.findAllByNombreContainingIgnoreCase(nombre);
		return lista;
	}

	/**
	 * Método para buscar una {@link LineaProduccion} por nombre de parada
	 *
	 * @param parada, cadena de caracteres a buscar en la columna nombre de la
	 *                parada
	 * @return lista de lineas de producción con coincidencia parcial o total en el
	 *         nombre de la parada
	 *
	 */
	@Override
	@Transactional(readOnly = true)
	public List<LineaProduccion> buscarLineaProduccionNombreParada(String parada) {
		List<LineaProduccion> lista = (List<LineaProduccion>) lineaProduccionRepository
				.findAllByParada_NombreContainingIgnoreCase(parada);
		// String ids = lista.stream()
		// .map(lp -> "'" + lp.getId() + "'")
		// .reduce((a, b) -> a + ", " + b)
		// .orElse("N/A");
		// logService.registra("LISTAR POR PARADA", "LINEA_PRODUCCION", "N/A", ids,
		// true);
		return lista;
	}

	/**
	 * Método para buscar una {@link LineaProduccion} por nombre de nave
	 *
	 * @param nave, cadena de caracteres a buscar en la columna nombre de la nave
	 * @return lista de lineas de producción con coincidencia parcial o total en el
	 *         nombre de la nave
	 *
	 */
	@Override
	@Transactional(readOnly = true)
	public List<LineaProduccion> buscarLineaProduccionNombreNave(String nave) {
		List<LineaProduccion> lista = (List<LineaProduccion>) lineaProduccionRepository
				.findAllByNave_NombreContainingIgnoreCase(nave);
		// String ids = lista.stream()
		// .map(lp -> "'" + lp.getId() + "'")
		// .reduce((a, b) -> a + ", " + b)
		// .orElse("N/A");
		// logService.registra("LISTAR POR NAVE", "LINEA_PRODUCCION", "N/A", ids, true);
		return lista;
	}
}
