package com.web_service.nave;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

import com.web_service.log.LogService;

@ExtendWith(MockitoExtension.class)
class NaveServiceTest {

	@Mock
	private NaveRepository naveRepository;

	@Mock
	private LogService logService;

	@InjectMocks
	private NaveServiceImplementation naveService;

	@Test
	void testCrearNave() {
		// given
		Nave nave = new Nave();
		nave.setNombre("nave1");

		when(naveRepository.save(nave)).thenReturn(nave);

		// when
		Nave result = naveService.nuevaNave(nave);

		// then
		assertNotNull(result);
		assertEquals("nave1", result.getNombre());
		verify(naveRepository, times(1)).save(nave);
		verify(logService, times(1)).registra("CREAR", "NAVE", "N/A", result.toString(), true);
	}

	// Duplicado manejado en ExceptionHandler, pero no se captura la excepcion por
	// el @ControllerAdvice
	// @Test
	// void testCrearNave_DeberiaLanzarExcepcionSiDuplicado() {
	// // given
	// Nave nave = new Nave();
	// nave.setNombre("nave1");
	//
	// when(naveRepository.save(nave)).thenThrow(new
	// DataIntegrityViolationException("Duplicate entry"));
	//
	// // when
	// try {
	// naveService.nuevaNave(nave);
	// } catch (DataIntegrityViolationException e) {
	// // then
	// assertEquals("Duplicado", e.getMessage());
	// verify(naveRepository, times(1)).save(nave);
	// verify(logService, times(1)).registra("CREAR", "Duplicado", "N/A", "N/A",
	// false);
	// }
	// }

	@Test
	void eliminarNave_deberiaEliminarNaveSiExiste() {
		// given
		Long id = 1L;
		Nave nave = new Nave();
		nave.setId(id);
		nave.setNombre("nave1");

		when(naveRepository.findById(id)).thenReturn(Optional.of(nave));

		// when
		boolean result = naveService.eliminarNave(id);

		// then
		assertEquals(true, result);
		verify(naveRepository, times(1)).deleteById(id);
		verify(logService, times(1)).registra("ELIMINAR", "NAVE", nave.toString(), "N/A", true);
	}

	@Test
	void eliminarNave_deberiaNoEliminarNaveSiNoExiste() {
		// given
		Long id = 1L;

		when(naveRepository.findById(id)).thenReturn(Optional.empty());

		// when
		boolean result = naveService.eliminarNave(id);

		// then
		assertEquals(false, result);
		verify(naveRepository, times(0)).deleteById(id);
		verify(logService, times(1)).registra("ELIMINAR", "NAVE", id.toString(), "N/A", false);
	}

	@Test
	void testModificarNave_deberiaModificarSiExiste() {
		// given
		Long id = 1L;
		Nave naveExistente = new Nave();
		naveExistente.setId(id);
		naveExistente.setNombre("nave1");

		Nave naveModificada = new Nave();
		naveModificada.setId(id);
		naveModificada.setNombre("naveModificada");

		when(naveRepository.findById(id)).thenReturn(Optional.of(naveExistente));

		// when
		Optional<Nave> result = naveService.modificarNave(naveModificada);

		// then
		assertNotNull(result);
		assertEquals(true, result.isPresent());
		assertEquals("naveModificada", result.get().getNombre());
		verify(naveRepository, times(1)).findById(id);
	}

	@Test
	void testModificarNave_deberiaNoModificarSiNoExiste() {
		// given
		Long id = 1L;
		Nave naveModificada = new Nave();
		naveModificada.setId(id);
		naveModificada.setNombre("naveModificada");

		when(naveRepository.findById(id)).thenReturn(Optional.empty());

		// when
		Optional<Nave> result = naveService.modificarNave(naveModificada);

		// then
		assertNotNull(result);
		assertEquals(false, result.isPresent());
		verify(naveRepository, times(1)).findById(id);
		verify(logService, times(1)).registra("MODIFICAR", "NAVE", "N/A", "No encontrado", false);
	}

	@Test
	void testListarNaves() {
		Nave nave1 = new Nave();
		nave1.setId(1L);
		nave1.setNombre("nave1");
		Nave nave2 = new Nave();
		nave2.setId(2L);
		nave2.setNombre("nave2");

		List<Nave> naves = List.of(nave1, nave2);
		when(naveRepository.findAll()).thenReturn(naves);

		List<Nave> result = (List<Nave>) naveService.listarNaves();

		assertNotNull(result);
		assertEquals(2, result.size());
		assertEquals("nave1", result.get(0).getNombre());
		assertEquals("nave2", result.get(1).getNombre());
		verify(naveRepository, times(1)).findAll();
	}

	@Test
	void testBuscarNaveNombre_deberiaRetornarNaveSiExiste() {
		// given
		String nombre = "nave1";
		Nave nave = new Nave();
		nave.setId(1L);
		nave.setNombre(nombre);

		when(naveRepository.findByNombre(nombre)).thenReturn(Optional.of(nave));

		// when
		Optional<Nave> result = naveService.buscarNaveNombre(nombre);

		// then
		assertNotNull(result);
		assertEquals(true, result.isPresent());
		assertEquals("nave1", result.get().getNombre());
		verify(naveRepository, times(1)).findByNombre(nombre);
	}
}
