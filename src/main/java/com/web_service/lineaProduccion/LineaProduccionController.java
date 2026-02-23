package com.web_service.lineaProduccion;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.web_service.Utils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/linea")
public class LineaProduccionController {

	@Autowired
	private LineaProduccionService lineaProduccionService;

	@GetMapping
	public Iterable<?> listarLineas() {
		return lineaProduccionService.listarLineasProduccion();
	}

	@GetMapping({ "/nombre/{str}", "/nombre/", "/nombre" })
	public Iterable<?> buscarNombreLinea(@PathVariable(required = false) String str) {
		if (str == null || str.isBlank())
			return List.of();
		else
			return lineaProduccionService.buscarLineaProduccionNombre(str);
	}

	@GetMapping({ "/nave/{str}", "/nave/", "/nave" })
	public Iterable<?> buscarNombreNave(@PathVariable(required = false) String str) {
		if (str == null || str.isBlank())
			return List.of();
		else
			return lineaProduccionService.buscarLineaProduccionNombreNave(str);
	}

	@GetMapping({ "/parada/{str}", "/parada/", "/parada" })
	public Iterable<?> buscarNombreParada(@PathVariable(required = false) String str) {
		if (str == null || str.isBlank())
			return List.of();
		else
			return lineaProduccionService.buscarLineaProduccionNombreParada(str);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> nuevaLineaProduccion(@Valid @RequestBody LineaProduccion lp, BindingResult br) {

		lp.setId(null);
		ResponseEntity<?> response = null;
		LineaProduccion linea = null;

		if (br.hasErrors())
			response = Utils.obtenerErrores(br);
		else {
			linea = lineaProduccionService.nuevaLineaProduccion(lp);
			response = ResponseEntity.status(HttpStatus.CREATED).body(linea);

		}
		return response;
	}

	@DeleteMapping("{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> eliminarLineaProduccion(@PathVariable String id) {
		if (lineaProduccionService.eliminarLineaProduccion(Long.valueOf(id)))
			return ResponseEntity.status(HttpStatus.OK).body("Elemento linea producción eliminado.");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Elemento no encontrado.");
	}

	@PutMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> modificarLineaProduccion(@Valid @RequestBody LineaProduccion lp, BindingResult br) {
		ResponseEntity<?> response = null;

		if (br.hasErrors())
			response = Utils.obtenerErrores(br);
		else {
			Optional<LineaProduccion> olp = lineaProduccionService.modificarLineaProduccion(lp);
			if (olp.isEmpty())
				response = ResponseEntity.status(HttpStatus.NOT_FOUND).body("Elemento no encontrado");
			else
				response = ResponseEntity.status(HttpStatus.OK).body(olp.get());
		}
		return response;
	}
}
