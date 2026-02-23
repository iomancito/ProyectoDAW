package com.web_service.parada;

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
public class ParadaRepositoryTest {

	@Autowired
	private ParadaRepository paradaRepository;
	
	@BeforeAll
	void setUp() {
	    paradaRepository.deleteAll();
	    
	    Parada p1 = new Parada();
	    p1.setNombre("Parada1");
	    Parada p2 = new Parada();
	    	p2.setNombre("Parada2");
	    	paradaRepository.save(p1);
	    	paradaRepository.save(p2);
	}
	
	@Test
	void testFindById() {
		Parada p = paradaRepository.findById(1L).orElse(null);
		assertNotNull(p);
		assertEquals("Parada1", p.getNombre());
	}
	
	@Test
	void findAll() {
		assertEquals(2, paradaRepository.findAll().size());
	}
	
	@Test
	void testFindByNombreContainingIgnoreCase() {
		List<Parada> l = paradaRepository.findByNombreContainingIgnoreCase("parada");
		assertEquals(2, l.size());
	}
	
	@Test
	void testSave() {
		Parada n = new Parada();
		n.setNombre("Parada3");
		Parada s = paradaRepository.save(n);
		assertNotNull(s);
		assertEquals(3, paradaRepository.findAll().size());
	}
	
	@Test
	void testDelete() {
		paradaRepository.deleteById(1L);
		assertNull(paradaRepository.findById(1L).orElse(null));
		List<Parada> l = paradaRepository.findAll();
		assertEquals(1, l.size());
	}
	
	@Test
	void testModificar() {
		Parada p = paradaRepository.findById(1L).orElse(null);
		assertNotNull(p);
		p.setNombre("ParadaModificada");
		Parada updated = paradaRepository.save(p);
		assertEquals("ParadaModificada", updated.getNombre());
		
		Parada fetched = paradaRepository.findById(1L).orElse(null);
		assertNotNull(fetched);
		assertEquals("ParadaModificada", fetched.getNombre());		
	}
}
