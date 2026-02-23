package com.web_service.material;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.web_service.log.LogService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class MaterialServiceImplementation implements MaterialService{

	private final LogService logService;
	private final MaterialRepository materialRepository;

	@Override
	public Material nuevoMaterial(Material material) {
			if(material == null) {
				logService.registra("CREAR", "MATERIAL", "N/A", "N/A", false);
				return null;
			}
	    		Material m = materialRepository.save(material);
	    		logService.registra("CREAR", "MATERIAL", "N/A", m.toString(), true);
	        return m;

	}
	@Override
	public Optional<Material> modificarMaterial(Material material) {
		Optional<Material> tmpMaterial = materialRepository.findById(material.getId());
		
		if(tmpMaterial.isPresent()) {
			Material noModificado = new Material();
			BeanUtils.copyProperties(tmpMaterial.get(), noModificado);
			BeanUtils.copyProperties(material, tmpMaterial.get());
			materialRepository.save(tmpMaterial.get());
			logService.registra("MODIFICAR", "MATERIAL", noModificado.toString(), tmpMaterial.get().toString(), true);
		}else {
			logService.registra("MODIFICAR", "MATERIAL", "N/A", "No encontrado", false);
		}
		return tmpMaterial;
	}

	@Override
	public boolean eliminarMaterial(Long id) {
		Optional<Material> material = materialRepository.findById(id);
		if(material.isEmpty()) {
			logService.registra("ELIMINAR", "MATERIAL", id.toString(), "N/A", false);
			return false;
		}
		materialRepository.deleteById(id);
		logService.registra("ELIMINAR", "MATERIAL", material.get().toString(), "N/A", true);
		return true;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Material> listarMaterial() {
		return materialRepository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Material> buscarMaterialReferencia(String str) {
		return materialRepository.findByReferenciaContainingIgnoreCase(str);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Material> buscarMaterialDescripcion(String str) {
		return materialRepository.findByDescripcionContainingIgnoreCase(str);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Material> buscarMaterialNombre(String str) {
		return materialRepository.findByNombreContainingIgnoreCase(str);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Material> findById(Long id) {
		return materialRepository.findById(id);
	}
}
