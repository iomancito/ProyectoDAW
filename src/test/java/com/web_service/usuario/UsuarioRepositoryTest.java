package com.web_service.usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.DirtiesContext;

import com.web_service.lineaProduccion.LineaProduccion;
import com.web_service.lineaProduccion.LineaProduccionRepository;
import com.web_service.nave.Nave;
import com.web_service.nave.NaveRepository;
import com.web_service.parada.Parada;
import com.web_service.parada.ParadaRepository;

@DataJpaTest
@TestInstance(Lifecycle.PER_CLASS)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class UsuarioRepositoryTest {

	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private LineaProduccionRepository lineaProduccion;
	@Autowired
	private ParadaRepository paradaRepository;
	@Autowired
	private NaveRepository naveRepository;
	
	@BeforeAll
	void setUp() {
	    usuarioRepository.deleteAll();

	    Nave n = new Nave();
	    n.setNombre("Nave A");
	    naveRepository.save(n);
	    Parada p = new Parada();
	    p.setNombre("Parada X");
	    paradaRepository.save(p);
	    LineaProduccion lp = new LineaProduccion();
	    lp.setNombre("Linea 1");
	    lp.setNave(n);
	    lp.setParada(p);
	    lineaProduccion.save(lp);
	    
	    Usuario u1 = new Usuario();
	    u1.setNombre("Juan Perez");
	    u1.setEmail("juan@valeo.com");
	    u1.setPassword("1234");
	    u1.setRol(RolUsuario.ADMINISTRADOR);
	    
	    Usuario u2 = new Usuario();
	    u2.setNombre("Maria Gomez");
	    u2.setEmail("maria@valeo.com");
	    u2.setPassword("abcd");
	    u2.setLineaAsignada(lineaProduccion.findById(1L).orElse(null));
	    u2.setRol(RolUsuario.USUARIO_LINEA);
	    usuarioRepository.save(u1);
	    	usuarioRepository.save(u2);
	}
	
	@Test
	void testFindById() {
		Usuario u = usuarioRepository.findById(1L).orElse(null);
		assertNotNull(u);
		assertEquals("Juan Perez", u.getNombre());
	}
	
	@Test
	void testFindAll() {
		assertEquals(2, usuarioRepository.findAll().size());
	}
	
	@Test
	void testSave() {
		Usuario u = new Usuario();
		u.setNombre("Carlos Ruiz");
		u.setEmail("Carlos@valeo.com");
		u.setPassword("xyz");
		u.setRol(RolUsuario.USUARIO_LINEA);
		u.setLineaAsignada(lineaProduccion.findById(1L).orElse(null));
		u.getLineaAsignada().setId(1L);
		usuarioRepository.save(u);
		assertEquals(3, usuarioRepository.findAll().size());
	}
	
	@Test
	void deleteUsuario() {
		usuarioRepository.deleteById(3L);
		assertEquals(2, usuarioRepository.findAll().size());
	}
	
	@Test
	void findByEmail() {
		Usuario u = usuarioRepository.findByEmail("maria@valeo.com").orElse(null);
		assertNotNull(u);
		assertEquals("Maria Gomez", u.getNombre());
	}
	
	@Test
	void findByNombreContainingIgnoreCase() {
		assertEquals(1, usuarioRepository.findByNombreContainingIgnoreCase("maria").size());
		assertEquals(1, usuarioRepository.findByNombreContainingIgnoreCase("PEREZ").size());
		assertEquals(0, usuarioRepository.findByNombreContainingIgnoreCase("xyz").size());
	}
	
	@Test
	void findByEmailContainingIgnoreCase() {
		assertEquals(2, usuarioRepository.findByEmailContainingIgnoreCase("valeo").size());
		assertEquals(1, usuarioRepository.findByEmailContainingIgnoreCase("MARIA").size());
		assertEquals(0, usuarioRepository.findByEmailContainingIgnoreCase("xyz").size());
	}
}
