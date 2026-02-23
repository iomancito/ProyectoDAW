package com.web_service.nave;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NaveRepository extends JpaRepository<Nave, Long>{
	Optional<Nave> findByNombre(String nombre);
}
