package com.web_service.parada;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.web_service.Utils;
import com.web_service.log.LogService;
import com.web_service.security.CustomUserDetails;

import lombok.RequiredArgsConstructor;

/**
 * Clase que implementa el servicio ParadaService.
 * 
 * <p>Los métodos definidos en {@link ParadaService} son implementados aquí.</p>
 * <p>Adicionalmente guarda registro de la operación en tabla log</p>
 * 
 * @author Rubén Lahoz Sáncehz
 * @version 1.0, 2025-08-22
 * 
 */
@Service
@Transactional
@RequiredArgsConstructor
public class ParadaServiceImplementation  implements ParadaService{

	private final ParadaRepository paradaRepository;
	private final LogService logService;
	
    public CustomUserDetails getUsuarioActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
            return (CustomUserDetails) authentication.getPrincipal();
        }
        return null; // o lanzar excepción si prefieres
    }
    
	/**
	 * Método para la creación de un {@link Parada}
	 * 
	 *  @param usuario, objeto de tipo {@link Parada}
	 *  @return el objeto {@link Parada} guardado en la base de datos
	 *  @exception {@link DataIntegrityViolationException} en caso de elemnto duplicado
	 */
	@Override
	public Parada nuevaParada(Parada parada) {
		if(parada == null) {
			logService.registra("CREAR", "PARADA", "N/A", "N/A", false);
			return null;
		}
		Parada p = paradaRepository.save(parada);
		logService.registra("CREAR", "PARADA", "N/A", p.toString(), true);
		return p;
	}

	/**
	 * Método para la eliminicación de un {@link Parada} dado un id
	 * 
	 * @param id, el id del {@link Parada} a eliminar de la base de datos
	 * @return true en caso de eliminación completada, false en caso contrario
	 * 
	 */
	@Override
	public boolean eliminarParada(Long id) {
		if(id == null) {
			logService.registra("ELIMINAR", "PARADA", "Null", "N/A", false);
			return false;
		}
		Optional<Parada> parada = paradaRepository.findById(id);
		if(parada.isPresent()) {
			
			paradaRepository.deleteById(id);
			
			logService.registra("ELIMINAR", "PARADA", parada.get().toString(), "N/A", true);
			return true;
		}
		logService.registra("ELIMINAR", "PARADA", id.toString(), "No encontrado", false);
		return false;
	}

	/**
	 * Método para buscar un {@link Parada} por nombre
	 *
	 *@param nombre, cadena de caracteres a buscar en la columna nombre
	 *@return devuelve un {@link Optional<Parada>} coincidencia parcial o total en el nombre
	 *
	 */
	@Override
	@Transactional(readOnly = true)
	public List<Parada> buscarParadaNombre(String nombre) {
		List<Parada> parada = List.of();
		if(nombre == null || nombre.isBlank()) {
			return parada;
		}
		nombre = nombre.trim();
		parada = paradaRepository.findByNombreContainingIgnoreCase(nombre);
		return parada;
	}

	/**
	 * Método para la modificación de un {@link Parada} 
	 * 
	 * @param usuario, datos de {@link Parada} para modificar
	 * @return devuelve un {@link Optional<Parada>} con el Usuario actualizado
	 * o vacío si la operación no se completó
	 * 
	 */
	@Override
	public Optional<Parada> modificarParada(Parada parada) {
		if(parada == null || parada.getId() == null) {
			logService.registra("MODIFICAR", "PARADA", "N/A", "N/A", false);
			return Optional.empty();
		}
		Optional<Parada> paradaExistente = paradaRepository.findById(parada.getId());
		
		if(paradaExistente.isPresent()) {
			Parada inicial = new Parada();
			BeanUtils.copyProperties(paradaExistente.get(), inicial);
			Utils.copyNonNullProperties(parada, paradaExistente.get());
			paradaRepository.save(paradaExistente.get());
			logService.registra("MODIFICAR", "PARADA", inicial.toString(), paradaExistente.get().toString(), true);
		}else {
			logService.registra("MODIFICAR", "PARADA", "N/A", "N/A", false);
		}
		return paradaExistente;
	}
	
	/**
	 * Listado de todos los paradas 
	 * 
	 * @return lista de {@link Parada} en la base de datos
	 */

	@Override
	@Transactional(readOnly = true)
	public List<Parada> listarParadas() {

		List<Parada> lista = paradaRepository.findAll();
		return lista;
	}

}
