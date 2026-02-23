package com.web_service.parada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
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

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class ParadaServiceTest {

	@Mock
	private ParadaRepository paradaRepository;
	@Mock
	private LogService logService;
	
	@InjectMocks
	private ParadaServiceImplementation paradaService;
	
	@Test
	void testnuevaParada_deberíaCrearParada() {
		Parada parada = Parada.builder().nombre("Parada1").build();
		
		when(paradaRepository.save(parada)).thenReturn(parada);
		
		Parada result = paradaService.nuevaParada(parada);
		
		assertNotNull(result);
		assertEquals("Parada1", result.getNombre());
		verify(paradaRepository, times(1)).save(parada);
		verify(logService, times(1)).registra("CREAR", "PARADA", "N/A", result.toString(), true);
	}
	
	@Test
	void testNuevaParada_noDeberiaCrearParadaSiEsNula() {
		paradaService.nuevaParada(null);
		verify(paradaRepository, times(0)).save(null);
		verify(logService, times(1)).registra("CREAR", "PARADA", "N/A", "N/A", false);
	}
	
	@Test
	void testNuevaParadaDuplicado_deberiaLanzarExcepcion() {
		Parada parada = new Parada();
		parada.setNombre("Parada1");
		
		when(paradaRepository.save(parada))
			.thenThrow(new DataIntegrityViolationException("Duplicate entry"));
		
		assertThrows(DataIntegrityViolationException.class, () -> 
			paradaService.nuevaParada(parada));
		
		verify(paradaRepository, times(1)).save(parada);
		//no registra el mensaje por que @ControllerAdvice solo se activa en el contexto de Spring MVC, 
		//es decir, cuando hay un request HTTP real que llega a un @Controller.
		//verify(logService, times(1)).registra("CREAR", "PARADA", "Duplicado", "N/A", false);
	}
	
	@Test
	void testEliminarParada_noDeberiaEliminarSiIdNulo() {
		boolean result = paradaService.eliminarParada(null);
		
		assertEquals(false, result);
		verify(paradaRepository, times(0)).findById(null);
		verify(paradaRepository, times(0)).deleteById(null);
		verify(logService, times(1)).registra("ELIMINAR", "PARADA", "Null", "N/A", false);
	}
	
	@Test
	void testEliminarParada_deberiaEliminarSiExiste() {
		Parada parada = Parada.builder().id(1L).nombre("Parada1").build();
				
		when(paradaRepository.findById(1L)).thenReturn(Optional.of(parada));
		
		boolean result = paradaService.eliminarParada(1L);
		
		assertEquals(true, result);
		verify(paradaRepository, times(1)).findById(1L);
		verify(paradaRepository, times(1)).deleteById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "PARADA", parada.toString(), "N/A", true);
	}
	
	@Test
	void testEliminarParada_deberiaNoEliminarSiNoExiste() {
				
		when(paradaRepository.findById(1L)).thenReturn(Optional.empty());
		
		boolean result = paradaService.eliminarParada(1L);
		
		assertEquals(false, result);
		verify(paradaRepository, times(1)).findById(1L);
		verify(paradaRepository, times(0)).deleteById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "PARADA", "1", "No encontrado", false);
	}
	
	@Test
	void testBuscarParadaNombre_deberiaRetornarListaSiCoincide() {
		Parada parada1 = Parada.builder().id(1L).nombre("Parada1").build();
		Parada parada2 = Parada.builder().id(1L).nombre("Parada2").build();
	
		List<Parada> paradas = List.of(parada1, parada2);
		
		when(paradaRepository.findByNombreContainingIgnoreCase("Parada"))
			.thenReturn(paradas);
		
		var result = paradaService.buscarParadaNombre("Parada");
		
		assertNotNull(result);
		assertEquals(2, result.size());
		verify(paradaRepository, times(1)).findByNombreContainingIgnoreCase("Parada");
	}
	
	@Test
	void testBuscarParadaNombre_deberiaRetornarListaVaciaSiNoCoincide() {
		when(paradaRepository.findByNombreContainingIgnoreCase("NoExiste"))
			.thenReturn(Arrays.asList());
		var result = paradaService.buscarParadaNombre("NoExiste");
		assertNotNull(result);
		assertEquals(0, result.size());
		verify(paradaRepository, times(1)).findByNombreContainingIgnoreCase("NoExiste");
	}
	
	@Test
	void testBuscarParadaNombre_deberiaRetornarListaVaciaSiNombreNulo() {
		var result = paradaService.buscarParadaNombre(null);
		assertNotNull(result);
		assertEquals(0, result.size());
		verify(paradaRepository, times(0)).findByNombreContainingIgnoreCase(null);
	}

	@Test
	void testModificarParada_deberiaModificarSiExiste() {
		
	   	Parada paradaExistente = new Parada();
		paradaExistente.setId(1L);
		paradaExistente.setNombre("Parada1");
		
		Parada paradaModificada = new Parada();
		paradaModificada.setId(1L);
		paradaModificada.setNombre("ParadaModificada");
		Parada inicial = new Parada();
		BeanUtils.copyProperties(paradaExistente, inicial);
		when(paradaRepository.findById(1L)).thenReturn(Optional.of(paradaExistente));
		when(paradaRepository.save(any(Parada.class))).thenReturn(paradaModificada);
		
		Optional<Parada> result = paradaService.modificarParada(paradaModificada);
		
		assertEquals(true, result.isPresent());
		assertEquals("ParadaModificada", result.get().getNombre());
		verify(paradaRepository, times(1)).findById(1L);
		verify(paradaRepository, times(1)).save(paradaExistente);
		verify(logService, times(1)).registra("MODIFICAR", "PARADA", inicial.toString(), paradaExistente.toString(), true);
		
		
	}
	
	@Test
	void testModificarParada_deberiaNoModificarSiNoExiste() {
		Parada paradaModificada = new Parada();
		paradaModificada.setId(1L);
		paradaModificada.setNombre("ParadaModificada");
		
		when(paradaRepository.findById(1L)).thenReturn(Optional.empty());
		
		Optional<Parada> result = paradaService.modificarParada(paradaModificada);
		
		assertEquals(true, result.isEmpty());
		verify(paradaRepository, times(1)).findById(1L);
		verify(paradaRepository, times(0)).save(paradaModificada);
		verify(logService, times(1)).registra("MODIFICAR", "PARADA", "N/A", "N/A", false);
	}
	
	@Test
	void testModificarParada_deberiaNoModificarSiParadaNula() {
		Optional<Parada> result = paradaService.modificarParada(null);
		
		assertEquals(true, result.isEmpty());
		verify(paradaRepository, times(0)).findById(null);
		verify(paradaRepository, times(0)).save(null);
		verify(logService, times(1)).registra("MODIFICAR", "PARADA", "N/A", "N/A", false);
	}
	
	@Test
	void testModificarParada_deberiaNoModificarSiIdNulo() {
		Parada paradaModificada = Parada.builder().nombre("ParadaModificada").id(null).build();
		
		Optional<Parada> result = paradaService.modificarParada(paradaModificada);
		
		assertEquals(true, result.isEmpty());
		verify(paradaRepository, times(0)).findById(null);
		verify(paradaRepository, times(0)).save(paradaModificada);
		verify(logService, times(1)).registra("MODIFICAR", "PARADA", "N/A", "N/A", false);
	}
	
	@Test
	void testBuscarParadaNombre_deberiaRetornarListaConParadasSiCoincideVaciaSiNoCoincide() {
		Parada parada1 = Parada.builder().id(1L).nombre("Parada1").build();
		Parada parada2 = Parada.builder().id(1L).nombre("Parada2").build();
		List<Parada> paradas = List.of(parada1, parada2);
		
		when(paradaRepository.findByNombreContainingIgnoreCase("Parada"))
			.thenReturn(paradas);
		
		var result = paradaService.buscarParadaNombre("Parada");
		
		assertNotNull(result);
		assertEquals(2, result.size());
		verify(paradaRepository, times(1)).findByNombreContainingIgnoreCase("Parada");
		
		when(paradaRepository.findByNombreContainingIgnoreCase("NoExiste"))
			.thenReturn(Arrays.asList());
		var resutlNoExiste = paradaService.buscarParadaNombre("NoExiste");
		assertNotNull(resutlNoExiste);
		assertEquals(0, resutlNoExiste.size());
		verify(paradaRepository, times(1)).findByNombreContainingIgnoreCase("NoExiste");
	}
	
	@Test
	void testListarParada_deberiaRetornarListaDeParadas() {
	    // given
		Parada parada1 = Parada.builder().id(1L).nombre("Parada1").build();
		Parada parada2 = Parada.builder().id(1L).nombre("Parada2").build();
		List<Parada> paradas = List.of(parada1, parada2);
	    when(paradaRepository.findAll()).thenReturn(paradas);

	    // when
	    List<Parada> result = paradaService.listarParadas();

	    // then
	    assertNotNull(result);
	    assertEquals(2, result.size());
	    assertEquals("Parada1", result.get(0).getNombre());
	    assertEquals("Parada2", result.get(1).getNombre());
	    verify(paradaRepository, times(1)).findAll();
	}
}
