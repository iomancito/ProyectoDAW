package com.web_service.nave;

import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.web_service.log.LogService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class NaveServiceImplementation implements NaveService{


	private final NaveRepository naveRepository;
	private final LogService logService;

	@Override
	public Nave nuevaNave(Nave nave) {
		if(nave == null) {
			logService.registra("CREAR", "NAVE", "N/A", "N/A", false);
			return null;
		}
		Nave n = naveRepository.save(nave);
		logService.registra("CREAR", "NAVE", "N/A", n.toString(), true);
		return n;
	}

	@Override
	public boolean eliminarNave(Long id) {
		Optional<Nave> n = naveRepository.findById(id);
		if(n.isPresent()) {
			naveRepository.deleteById(id);
			logService.registra("ELIMINAR", "NAVE", n.get().toString(), "N/A", true);
			return true;
		}
		logService.registra("ELIMINAR", "NAVE", id.toString(), "N/A", false);
		return false;
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Nave> buscarNaveNombre(String nombre) {

		return naveRepository.findByNombre(nombre);
	}

	@Override
	public Optional<Nave> modificarNave(Nave nave) {
		Optional<Nave> tmpNave = naveRepository.findById(nave.getId());
		
		if(tmpNave.isPresent()) {
			Nave noModificada = new Nave();
			BeanUtils.copyProperties(tmpNave.get(), noModificada);
			BeanUtils.copyProperties(nave, tmpNave.get());
			logService.registra("MODIFICAR", "NAVE", noModificada.toString(), tmpNave.toString(), true);
		}else {
			logService.registra("MODIFICAR", "NAVE", "N/A", "No encontrado", false);
		}
		
		return tmpNave;
	}

	@Override
	@Transactional(readOnly = true)
	public Iterable<Nave> listarNaves() {
		return naveRepository.findAll();
	}
	
}
