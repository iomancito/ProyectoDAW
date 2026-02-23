package com.web_service.material;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

@ExtendWith(MockitoExtension.class)
class MaterialServiceTest {

    @Mock
    private MaterialRepository materialRepository;
    @Mock
    private LogService logService;
    
    @InjectMocks
    private MaterialServiceImplementation materialService;

    @Test
    void nuevoMaterial_deberiaGuardarMaterial() {
        // given
        Material material = new Material();
        material.setNombre("Tornillo");
        
        when(materialRepository.save(material)).thenReturn(material);

        // when
        Material result = materialService.nuevoMaterial(material);

        // then
        assertNotNull(result);
        assertEquals("Tornillo", result.getNombre());
        verify(materialRepository, times(1)).save(material);
        verify(logService, times(1)).registra("CREAR", "MATERIAL", "N/A", result.toString(), true);
    }

    @Test
    void nuevoMaterial_deberiaLanzarExcepcionSiDuplicado() {
        // given
        Material material = new Material();
        material.setNombre("Tornillo");

        when(materialRepository.save(material))
            .thenThrow(new DataIntegrityViolationException("Duplicado"));

        // when + then
        assertThrows(DataIntegrityViolationException.class, 
            () -> materialService.nuevoMaterial(material));

        verify(materialRepository, times(1)).save(material);
        //no registra el mensaje por que @ControllerAdvice solo se activa en el contexto de Spring MVC, 
  		//es decir, cuando hay un request HTTP real que llega a un @Controller.
        //verify(logService, times(1)).registra("CREAR", "Duplicado", "N/A", "N/A", false);
    }
    
    @Test
    void eliminarMaterial_deberiaEliminarMaterialSiExiste() {
    		// given
    		Material material = new Material();
    		material.setId(1L);
    		// when
		when(materialRepository.findById(1L)).thenReturn(Optional.of(material));		
		boolean result = materialService.eliminarMaterial(1L);
		// then
		assertEquals(true, result);
		verify(materialRepository, times(1)).deleteById(1L);
		verify(logService, times(1)).registra("ELIMINAR", "MATERIAL", material.toString(), "N/A", true);
    }
    
    @Test
    void eliminarMaterial_deberiaRetornalFalseSiNoExiste() {
    		//when    		
    		when(materialRepository.findById(1L)).thenReturn(Optional.empty());
    		boolean result = materialService.eliminarMaterial(1L);
    		//then
    		assertEquals(false, result);
    		//verify(materialRepository, times(1)).deleteById(1L);
    		verify(logService, times(1)).registra("ELIMINAR", "MATERIAL", "1", "N/A", false);
    }

    @Test
    void modificarMaterial_deberiaModificarSiExiste() {
		// given
		Material existingMaterial = new Material();
		existingMaterial.setId(1L);
		existingMaterial.setNombre("Tornillo");
		Material inicial = new Material();
		BeanUtils.copyProperties(existingMaterial, inicial);
		Material updatedMaterial = new Material();
		updatedMaterial.setId(1L);
		updatedMaterial.setNombre("Tornillo Modificado");

		when(materialRepository.findById(1L)).thenReturn(Optional.of(existingMaterial));

		// when
		Optional<Material> result = materialService.modificarMaterial(updatedMaterial);
		// then
		assertNotNull(result);
		assertEquals(true, result.isPresent());
		assertEquals("Tornillo Modificado", result.get().getNombre());
		verify(materialRepository, times(1)).findById(1L);
		verify(materialRepository, times(1)).save(existingMaterial);
		assertEquals(existingMaterial.getNombre(), result.get().getNombre());
		verify(logService, times(1)).registra("MODIFICAR", "MATERIAL", inicial.toString(), result.get().toString(), true);
	}

	@Test
	void modificarMaterial_deberiaNoModificarSiNoExiste() {
		// given
		Material updatedMaterial = new Material();
		updatedMaterial.setId(1L);
		updatedMaterial.setNombre("Tornillo Modificado");

		when(materialRepository.findById(1L)).thenReturn(Optional.empty());

		// when
		Optional<Material> result = materialService.modificarMaterial(updatedMaterial);
		// then
		assertNotNull(result);
		assertEquals(false, result.isPresent());
		verify(materialRepository, times(1)).findById(1L);
		verify(materialRepository, times(0)).save(updatedMaterial);
		verify(logService, times(1)).registra("MODIFICAR", "MATERIAL", "N/A", "No encontrado", false);
	}
	
	@Test
	void listarMaterial_deberiaRetornarListaDeMateriales() {
	    // given
	    Material m1 = new Material();
	    m1.setId(1L);
	    m1.setNombre("Tornillo");

	    Material m2 = new Material();
	    m2.setId(2L);
	    m2.setNombre("Tuerca");

	    List<Material> materiales = List.of(m1, m2);
	    when(materialRepository.findAll()).thenReturn(materiales);

	    // when
	    List<Material> result = materialService.listarMaterial();

	    // then
	    assertNotNull(result);
	    assertEquals(2, result.size());
	    assertEquals("Tornillo", result.get(0).getNombre());
	    assertEquals("Tuerca", result.get(1).getNombre());
	    verify(materialRepository, times(1)).findAll();
	}

	@Test
	void findById_deberiaRetornarMaterialCuandoExiste() {
	    // given
	    Material material = new Material();
	    material.setId(1L);
	    material.setNombre("Tornillo");
	    when(materialRepository.findById(1L)).thenReturn(Optional.of(material));

	    // when
	    Material result = materialService.findById(1L).orElseThrow();

	    // then
	    assertNotNull(result);
	    assertEquals(1L, result.getId());
	    assertEquals("Tornillo", result.getNombre());
	    verify(materialRepository, times(1)).findById(1L);
	}
	
	@Test
	void findByReferencia_deberiaRetornarMaterialesQueContienenCadena() {
		//given
		Material m1 = new Material();
		Material m2 = new Material();
		m1.setReferencia("ABC123");
		m2.setReferencia("XYZ123");
		List<Material> materiales = List.of(m1, m2);
		when(materialRepository.findByReferenciaContainingIgnoreCase("123")).thenReturn(materiales);
		
		//when
		List<Material> result = materialService.buscarMaterialReferencia("123");
		//then
		assertNotNull(result);
		assertEquals(2, result.size());
		verify(materialRepository, times(1)).findByReferenciaContainingIgnoreCase("123");
	}
	
	@Test
	void findByDescripcion_deberiaRetornarMaterialesQueContienenCadena() {
		Material m1 = new Material();
		Material m2 = new Material();
		
		m1.setDescripcion("Descripcion uno");
		m2.setDescripcion("Otra descripcion");
		
		List<Material> materiales = List.of(m1, m2);
		when(materialRepository.findByDescripcionContainingIgnoreCase("descripcion")).thenReturn(materiales);
		
		List<Material> result = materialService.buscarMaterialDescripcion("descripcion");
		
		assertNotNull(result);
		assertEquals(2, result.size());
		verify(materialRepository, times(1)).findByDescripcionContainingIgnoreCase("descripcion");
	}
	
	@Test
	void findByNombre_deberiaRetornarMaterialesQueContienenCadena() {
		Material m1 = new Material();
		Material m2 = new Material();
		
		m1.setNombre("Tornillo");
		m2.setNombre("Tuerca");
		
		List<Material> materiales = List.of(m1, m2);
		when(materialRepository.findByNombreContainingIgnoreCase("o")).thenReturn(materiales);
		
		List<Material> result = materialService.buscarMaterialNombre("o");
		
		assertNotNull(result);
		assertEquals(2, result.size());
		verify(materialRepository, times(1)).findByNombreContainingIgnoreCase("o");
	}
}
