package com.web_service.material;

import java.util.List;
import java.util.Optional;

public interface MaterialService {

	public Material nuevoMaterial(Material material);
	
	public Optional<Material> modificarMaterial(Material material);
	
	public boolean eliminarMaterial(Long id);
	
	public List<Material> listarMaterial();
	
	public List<Material> buscarMaterialReferencia(String str);
	
	public List<Material> buscarMaterialDescripcion(String str);
	
	public List<Material> buscarMaterialNombre(String str);
	
	public Optional<Material> findById(Long id);
}
