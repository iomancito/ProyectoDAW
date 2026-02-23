package com.web_service.material;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.DirtiesContext;

@DataJpaTest
@TestInstance(Lifecycle.PER_CLASS)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class MaterialRepositoryTest {

	@Autowired
	private MaterialRepository materialRepository;
	
	@BeforeAll
	void setUp() {
	    materialRepository.deleteAll();

	    Material m1 = new Material();
	    m1.setNombre("Tornillo");
	    m1.setDescripcion("Una descripcion");
	    m1.setReferencia("REF123");

	    Material m2 = new Material();
	    m2.setNombre("Tuerca");
	    m2.setDescripcion("Otra descripcion");
	    m2.setReferencia("ABC123");

	    materialRepository.save(m1);
	    materialRepository.save(m2);
	}
	
	@Test
	void testFindById() {
		Material m = materialRepository.findById(1L).orElse(null);
		List<Material> materials = materialRepository.findAll();
		materials.stream().forEach(mat -> System.out.println(mat.getId()));
		assertNotNull(m);
		assertEquals("Tornillo", m.getNombre());
	}
	
	@Test
	void testFindAll() {
		List<Material> materials = materialRepository.findAll();
		assertEquals(2, materials.size());
	}
	
	@Test
	void testSave() {
		Material m = new Material();
		m.setNombre("Arandela");
		m.setDescripcion("Descripcion arandela");
		m.setReferencia("XYZ789");
		
		Material saved = materialRepository.save(m);
		assertNotNull(saved);
		assertNotNull(saved.getId());
		assertEquals("Arandela", saved.getNombre());
		
		List<Material> materials = materialRepository.findAll();
		assertEquals(3, materials.size());
	}
	
	@Test
	void deleteById() {
		materialRepository.deleteById(1L);
		assertNull(materialRepository.findById(1L).orElse(null));
		List<Material> materials = materialRepository.findAll();
		assertEquals(1, materials.size());
	}
	
	@Test
	void findByNombreContainingIgnoreCase() {
		List<Material> materials = materialRepository.findByNombreContainingIgnoreCase("tor");
		assertEquals(1, materials.size());
		assertEquals("Tornillo", materials.get(0).getNombre());
	}
	
	@Test
	void findByReferenciaContainingIgnoreCase() {
		List<Material> materials = materialRepository.findByReferenciaContainingIgnoreCase("123");
		assertEquals(2, materials.size());
	}
	
	@Test
	void findByDescripcionContainingIgnoreCase() {
		List<Material> materials = materialRepository.findByDescripcionContainingIgnoreCase("descripcion");
		assertEquals(2, materials.size());
	}
	
	@Test
	void updateMaterial() {
		Material m = materialRepository.findById(1L).orElse(null);
		assertNotNull(m);
		m.setNombre("Tornillo Modificado");
		Material updated = materialRepository.save(m);
		assertEquals("Tornillo Modificado", updated.getNombre());
		
		Material fetched = materialRepository.findById(1L).orElse(null);
		assertNotNull(fetched);
		assertEquals("Tornillo Modificado", fetched.getNombre());
	}	
}
