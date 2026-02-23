package com.web_service.parada;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParadaRepository extends JpaRepository<Parada, Long> {
    List<Parada> findByNombreContainingIgnoreCase(String nombre);
}