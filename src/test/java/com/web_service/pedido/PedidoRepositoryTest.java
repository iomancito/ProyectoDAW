package com.web_service.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.annotation.DirtiesContext;

import com.web_service.lineaProduccion.LineaProduccion;
import com.web_service.lineaProduccion.LineaProduccionRepository;
import com.web_service.material.Material;
import com.web_service.material.MaterialRepository;
import com.web_service.nave.Nave;
import com.web_service.nave.NaveRepository;
import com.web_service.parada.Parada;
import com.web_service.parada.ParadaRepository;
import com.web_service.pedidos.EstadoPedido;
import com.web_service.pedidos.Pedido;
import com.web_service.pedidos.PedidoRepository;
import com.web_service.pedidos.PedidoSpecifications;
import com.web_service.usuario.RolUsuario;
import com.web_service.usuario.Usuario;
import com.web_service.usuario.UsuarioRepository;

@DataJpaTest
@TestInstance(Lifecycle.PER_CLASS)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class PedidoRepositoryTest {

	@Autowired
	private PedidoRepository pedidoRepository;
	@Autowired
	private LineaProduccionRepository lineaRepository;
	@Autowired
	private NaveRepository naveRepository;
	@Autowired
	private ParadaRepository paradaRepository;
	@Autowired
	private MaterialRepository materialRepository;
	@Autowired
	private UsuarioRepository usuarioRepository;
	
	@BeforeAll
	void setUp() {
		pedidoRepository.deleteAll();
		Pedido p1 = crearPedido("Nave1", "Parada1", "Linea1", "Material1", "Ref1", "Admin1", "valid@email1.com");
		Pedido p2 = crearPedido("Nave2", "Parada2", "Linea2", "Material2", "Ref2", "Admin2", "valid@email2.com");
		pedidoRepository.save(p1);
		pedidoRepository.save(p2);
		
	}
	
	@Test
	void testSave() {
		System.out.println("Número de pedidos antes de crear uno nuevo: " + pedidoRepository.findAll().size());
		Pedido p = crearPedido("Nave3", "Parada3", "Linea3", "Material3", "Ref3", "Usuario3", "valid@email3.com");
		Pedido pGuardado = pedidoRepository.save(p);
		assertEquals(p.getCantidad(), pGuardado.getCantidad());
		assertEquals(p.getEstado(), pGuardado.getEstado());
		assertEquals(p.getLineaProduccion().getNombre(), pGuardado.getLineaProduccion().getNombre());
		assertEquals(p.getMaterial().getNombre(), pGuardado.getMaterial().getNombre());
		assertEquals(p.getParada().getNombre(), pGuardado.getParada().getNombre());
		assertEquals(p.getUsuario().getNombre(), pGuardado.getUsuario().getNombre());
		assertEquals(3, pedidoRepository.findAll().size());
	}
	
	@Test
	void testFindAll() {
		List<Pedido> lp = pedidoRepository.findAll();
		assertEquals(2, lp.size());
	}
	
	@Test
	void testFindById() {
		Pedido p = pedidoRepository.findById(1L).orElse(null);
		assertNotNull(p);
		assertEquals(p.getMaterial().getNombre(), "Material1");
	}
	
	@Test
	void testDelete() {
		pedidoRepository.deleteById(1L);
		Pedido p = pedidoRepository.findById(1L).orElse(null);
		assertEquals(null, p);
		assertEquals(1, pedidoRepository.findAll().size());
	}
	
	@Test
	void testUpdate() {
		Pedido p = pedidoRepository.findById(1L).orElse(null);
		assertNotNull(p);
		p.setCantidad(10);
		p.setEstado(EstadoPedido.ENVIADO);
		pedidoRepository.save(p);
		Pedido p2 = pedidoRepository.findById(1L).orElse(null);
		assertNotNull(p2);
		assertEquals(10, p2.getCantidad());
		assertEquals(EstadoPedido.ENVIADO, p2.getEstado());
	}
	
	@Test
	void testSpecificQuery() {
		Specification<Pedido> spec = Specification.allOf(
	            PedidoSpecifications.conUsuario(1L),
	            PedidoSpecifications.conParada(1L),
	            PedidoSpecifications.conLinea(1L)
	    );
		List<Pedido> lp = pedidoRepository.findAll(spec);
		assertEquals(1, lp.size());
		lp.forEach(p -> {
			assertEquals("Material1", p.getMaterial().getNombre());
		});
		
	}
	
	Pedido crearPedido(String nombreNave, 
			String nombreParada, 
			String nombreLinea, 
			String nombreMaterial, 
			String referenciaMaterial, 
			String nombreUsuario,
			String emailUsuario)
	{
		Nave n = new Nave();
		n.setNombre(nombreNave);
		naveRepository.save(n);
		Parada p = new Parada();
		p.setNombre(nombreParada);
		paradaRepository.save(p);
		LineaProduccion lp = new LineaProduccion();
		lp.setNave(n);
		lp.setParada(p);
		lp.setNombre(nombreLinea);
		lineaRepository.save(lp);
		Material m = new Material();
		m.setNombre(nombreMaterial);
		m.setReferencia(referenciaMaterial);
		materialRepository.save(m);
		Usuario u = new Usuario();
		u.setNombre(nombreUsuario);
		u.setPassword("password!1Q");
		u.setEmail(emailUsuario);
		u.setRol(RolUsuario.USUARIO_ALMACEN);
		usuarioRepository.save(u);
		Pedido p1 = new Pedido();
		p1.setCantidad(5);
		p1.setLineaProduccion(lp);
		p1.setMaterial(m);
		p1.setParada(p);
		p1.setUsuario(u);
		p1.setEstado(EstadoPedido.SOLICITADO);
		return p1;
	}
	
}
