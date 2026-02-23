package com.web_service.lineaProduccion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LineaProduccionRepository extends JpaRepository<LineaProduccion, Long> {
	
	public List<LineaProduccion> findAllByNombreContainingIgnoreCase(String parada);
	public List<LineaProduccion> findAllByParada_NombreContainingIgnoreCase(String nombreParada);
	public List<LineaProduccion> findAllByNave_NombreContainingIgnoreCase(String nombreNave);
}