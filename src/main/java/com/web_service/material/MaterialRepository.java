package com.web_service.material;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long>{
	List<Material> findByDescripcionContainingIgnoreCase(String descripcion);
	List<Material> findByNombreContainingIgnoreCase(String nombre);
	List<Material> findByReferenciaContainingIgnoreCase(String referencia);
}
