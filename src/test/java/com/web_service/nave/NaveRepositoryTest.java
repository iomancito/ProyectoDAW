package com.web_service.nave;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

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
public class NaveRepositoryTest {

	@Autowired
	private NaveRepository naveRepository;
	
	@BeforeAll
	void setUp() {
	    naveRepository.deleteAll();
	    
	    Nave n1 = new Nave();
	    n1.setNombre("Nave1");
	    Nave n2 = new Nave();
	    n2.setNombre("Nave2");
	    naveRepository.save(n1);
	    	naveRepository.save(n2);	    
	}
	
	@Test
	void testFindById() {
		Nave n = naveRepository.findById(1L).orElse(null);
		assertNotNull(n);
		assertEquals("Nave1", n.getNombre());
	}
	
	@Test
	void findByNombre() {
		Nave n = naveRepository.findByNombre("Nave2").orElse(null);
		assertNotNull(n);
		assertEquals("Nave2", n.getNombre());
	}
	
	@Test
	void testSave() {
		Nave n = new Nave();
		n.setNombre("Nave3");
		assertNotNull(naveRepository.save(n));
		assertEquals("Nave3", naveRepository.findByNombre("Nave3").orElse(null).getNombre());
		assertEquals(3, naveRepository.findAll().size());
	}
	
	@Test
	void testFindAll() {
		assertEquals(2, naveRepository.findAll().size());
	}
	
	@Test
	void testDelete() {
		naveRepository.deleteById(1L);
		assertNull(naveRepository.findById(1L).orElse(null));
		assertEquals(1, naveRepository.findAll().size());
	}
	
	@Test
	void testUpdate() {
		Nave fetched = naveRepository.findById(1L).orElse(null);
		assertNotNull(fetched);
		fetched.setNombre("Nave1Updated");
		naveRepository.save(fetched);
		Nave updated = naveRepository.findById(1L).orElse(null);
		assertNotNull(updated);
		assertEquals("Nave1Updated", updated.getNombre());
	}
}
