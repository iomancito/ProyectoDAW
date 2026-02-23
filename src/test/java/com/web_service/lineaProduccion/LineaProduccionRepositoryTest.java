package com.web_service.lineaProduccion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.DirtiesContext;

import com.web_service.nave.Nave;
import com.web_service.nave.NaveRepository;
import com.web_service.parada.Parada;
import com.web_service.parada.ParadaRepository;

@DataJpaTest
@TestInstance(Lifecycle.PER_CLASS)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class LineaProduccionRepositoryTest {

	@Autowired
	private LineaProduccionRepository lineaRepository;
	@Autowired
	private ParadaRepository paradaRepository;
	@Autowired
	private NaveRepository naveRepository;
	
	@BeforeAll
	void setUp() {
		lineaRepository.deleteAll();
		
		Nave n = new Nave();
		n.setNombre("nave1");
		naveRepository.save(n);
		Parada p = new Parada();
		p.setNombre("parada1");
		paradaRepository.save(p);
		LineaProduccion p1 = new LineaProduccion();
		p1.setNave(n);
		p1.setParada(p);
		p1.setNombre("linea1");
		LineaProduccion p2 = new LineaProduccion();
		p2.setNave(n);
		p2.setParada(p);
		p2.setNombre("linea2");
		lineaRepository.save(p1);
		lineaRepository.save(p2);
	}
	
	@Test
	void testFindById() {
		LineaProduccion p = lineaRepository.findById(1L).orElse(null);
		assertNotNull(p);
		assertEquals("linea1", p.getNombre());
	}
	
	@Test
	void testFindAll() {
		List<LineaProduccion> l = lineaRepository.findAll();
		assertEquals(2, l.size());
	}
	
	@Test
	void testSave() {
		Nave n = new Nave();
		n.setNombre("nave2");
		naveRepository.save(n);
		Parada p = new Parada();
		p.setNombre("parada2");
		paradaRepository.save(p);
		LineaProduccion l = new LineaProduccion();
		l.setNave(n);
		l.setParada(p);
		l.setNombre("linea3");
		//test Save
		LineaProduccion ls = lineaRepository.save(l);
		assertNotNull(ls);
		assertEquals("linea3", ls.getNombre());
		assertEquals(3, lineaRepository.findAll().size());
	}
	
	@Test
	void testUpdate() {
		LineaProduccion fetched = lineaRepository.findById(1L).orElse(null);
		assertNotNull(fetched);
		assertEquals("linea1", fetched.getNombre());
		fetched.setNombre("linea4");
		LineaProduccion update = lineaRepository.save(fetched);
		assertEquals(update.getNombre(), lineaRepository.findById(1L).orElse(null).getNombre());
	}
	
	@Test
	void testfindAllByNombreContainingIgnoreCase() {
		List<LineaProduccion> l = lineaRepository.findAllByNombreContainingIgnoreCase("linea");
		assertEquals(2, l.size());
		l = lineaRepository.findAllByNombreContainingIgnoreCase("2");
		assertEquals(1, l.size());
	}
	
	@Test
	void testfindAllByParada_NombreContainingIgnoreCase() {
		List<LineaProduccion> l = lineaRepository.findAllByParada_NombreContainingIgnoreCase("parada");
		assertEquals(2, l.size());
		l = lineaRepository.findAllByParada_NombreContainingIgnoreCase("asd");
		assertEquals(0, l.size());
	}
	
	@Test
	void testfindAllByNave_NombreContainingIgnoreCase() {
		List<LineaProduccion> l = lineaRepository.findAllByNave_NombreContainingIgnoreCase("nave");
		assertEquals(2, l.size());
		l = lineaRepository.findAllByNave_NombreContainingIgnoreCase("asd");
		assertEquals(0, l.size());
	}
}
