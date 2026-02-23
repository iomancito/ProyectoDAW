package com.web_service.lineaProduccion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException;

import com.web_service.log.LogService;
import com.web_service.nave.Nave;
import com.web_service.parada.Parada;

@ExtendWith(MockitoExtension.class)
public class LineaProduccionServiceTest {

	@Mock
	private LineaProduccionRepository lineaRepository;
	
	@Mock
	private LogService logService;
	
	@InjectMocks
	private LineaProduccionServiceImplementation lineaService;
	
	@Test
	void nuevaLineaProduccion_deberiaGuardarSiExiste() {
		Parada p = new Parada();
		p.setNombre("parada");
		Nave n = new Nave();
		n.setNombre("nave");
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre("linea1");
		lp.setId(1L);

		when(lineaRepository.save(lp)).thenReturn(lp);
		
		LineaProduccion result = lineaService.nuevaLineaProduccion(lp);
		
		assertNotNull(result);
		assertEquals("linea1",result.getNombre());
		verify(lineaRepository, times(1)).save(lp);
		verify(logService, times(1)).registra("CREAR", "LINEA_PRODUCCION", "N/A", result.toString(), true);
	}
	
	@Test
	void nuevaListaProduccion_LanzarExcepcionSiNoExiste() {
		Parada p = new Parada();
		p.setNombre("parada");
		Nave n = new Nave();
		n.setNombre("nave");
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre("linea1");
		lp.setId(1L);
		
		when(lineaRepository.save(lp))
		.thenThrow(new DataIntegrityViolationException("Duplicado"));
		
		assertThrows(DataIntegrityViolationException.class,
				() -> lineaService.nuevaLineaProduccion(lp));
		
		verify(lineaRepository, times(1)).save(lp);
		verify(logService, times(1)).registra("CREAR", "LINEA_PRODUCCION", "Duplicado", lp.toString(), false);
	}
	
	@Test
	void eliminarLineaProduccion_SiExiste() {
		Parada p = new Parada();
		p.setNombre("parada");
		Nave n = new Nave();
		n.setNombre("nave");
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre("linea1");
		lp.setId(1L);
		
		when(lineaRepository.findById(1L)).thenReturn(Optional.of(lp));
		boolean result = lineaService.eliminarLineaProduccion(1L);
		
		assertTrue(result);
		verify(lineaRepository, times(1)).deleteById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "LINEA_PRODUCCION", lp.toString(), "N/A", true);
	}
	
	@Test
	void elinarLineaProduccion_falseSiNoExiste() {
		when(lineaRepository.findById(1L)).thenReturn(Optional.empty());
		boolean result = lineaService.eliminarLineaProduccion(1L);
		
		assertFalse(result);
		verify(logService, times(1)).registra("ELIMINAR", "LINEA_PRODUCCION", "N/A", "N/A", false);
	}
	
	@Test
	void modificarLineaProduccion() {
		Parada p = new Parada();
		p.setNombre("parada");
		Nave n = new Nave();
		n.setNombre("nave");
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre("linea1");
		lp.setId(1L);
		LineaProduccion inicial = new LineaProduccion();
		BeanUtils.copyProperties(lp, inicial);
		LineaProduccion lp2 = new LineaProduccion();
		lp2.setNave(n);
		lp2.setParada(p);
		lp2.setNombre("linea1Modificada");
		lp2.setId(1L);
		
		when(lineaRepository.findById(1L)).thenReturn(Optional.of(lp));
		
		Optional<LineaProduccion> result = lineaService.modificarLineaProduccion(lp2);
		
		assertNotNull(result);
		assertEquals("linea1Modificada", result.get().getNombre());
		verify(lineaRepository, times(1)).findById(1L);
		//verify(lineaRepository, times(1)).save(lp2);
		verify(logService, times(1)).registra("MODIFICAR", "LINEA_PRODUCCION", inicial.toString(), result.get().toString(), true);
	}
	
	@Test
	void modificarMaterial_deberiaNoModificarSiNoExiste() {
		Parada p = new Parada();
		p.setNombre("parada");
		Nave n = new Nave();
		n.setNombre("nave");
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre("linea1Modificada");
		lp.setId(1L);
		
		when(lineaRepository.findById(1L)).thenReturn(Optional.empty());
		
		Optional<LineaProduccion> result = lineaService.modificarLineaProduccion(lp);
		
		assertTrue(result.isEmpty());
		verify(logService, times(1)).registra("MODIFICAR", "LINEA_PRODUCCION", "N/A", "No encontrado", false);
	}
	
	@Test
	void listarLineasProduccion() {
		Parada p = new Parada();
		p.setNombre("Parada");
		Nave n = new Nave();
		n.setNombre("Nave");
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre("Linea1");
		lp.setId(1L);
		LineaProduccion lp2 = new LineaProduccion();
		lp2.setNave(n);
		lp2.setParada(p);
		lp2.setNombre("Linea2");
		lp2.setId(2L);
		
		when(lineaRepository.findAll()).thenReturn(List.of(lp,lp2));
		
		List<LineaProduccion> result = lineaService.listarLineasProduccion();
		
		assertEquals(2, result.size());
	}
	
	@Test
	void listarLineasNombre() {
		Parada p = new Parada();
		p.setNombre("Parada");
		Nave n = new Nave();
		n.setNombre("Nave");
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre("Linea1");
		lp.setId(1L);
		LineaProduccion lp2 = new LineaProduccion();
		lp2.setNave(n);
		lp2.setParada(p);
		lp2.setNombre("Linea2");
		lp2.setId(2L);
		
		when(lineaRepository.findAllByNombreContainingIgnoreCase("linea")).thenReturn(List.of(lp,lp2));
		
		List<LineaProduccion> result = lineaService.buscarLineaProduccionNombre("linea");
		
		assertEquals(2, result.size());
		verify(lineaRepository,times(1)).findAllByNombreContainingIgnoreCase("linea");
	}
	
	@Test
	void listarLineasNombreParada() {
		Parada p = new Parada();
		p.setNombre("Parada");
		Nave n = new Nave();
		n.setNombre("Nave");
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre("Linea1");
		lp.setId(1L);
		Parada p2 = new Parada();
		p.setNombre("Parada2");
		Nave n2 = new Nave();
		n.setNombre("Nave2");
		LineaProduccion lp2 = new LineaProduccion();
		lp2.setNave(n2);
		lp2.setParada(p2);
		lp2.setNombre("Linea2");
		lp2.setId(2L);
		
		when(lineaRepository.findAllByParada_NombreContainingIgnoreCase("parada")).thenReturn(List.of(lp,lp2));
		
		List<LineaProduccion> result = lineaService.buscarLineaProduccionNombreParada("parada");
		
		assertEquals(2, result.size());
		verify(lineaRepository, times(1)).findAllByParada_NombreContainingIgnoreCase("parada");
	}
	
	@Test
	void listarLineasNombreNave() {
		Parada p = new Parada();
		p.setNombre("Parada");
		Nave n = new Nave();
		n.setNombre("Nave");
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre("Linea1");
		lp.setId(1L);
		Parada p2 = new Parada();
		p.setNombre("Parada2");
		Nave n2 = new Nave();
		n.setNombre("Nave2");
		LineaProduccion lp2 = new LineaProduccion();
		lp2.setNave(n2);
		lp2.setParada(p2);
		lp2.setNombre("Linea2");
		lp2.setId(2L);
		
		when(lineaRepository.findAllByNave_NombreContainingIgnoreCase("nave")).thenReturn(List.of(lp,lp2));
		
		List<LineaProduccion> result = lineaService.buscarLineaProduccionNombreNave("nave");
		
		assertEquals(2, result.size());
		verify(lineaRepository, times(1)).findAllByNave_NombreContainingIgnoreCase("nave");
	}
}
