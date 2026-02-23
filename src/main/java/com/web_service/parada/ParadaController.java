package com.web_service.parada;

import java.util.List;
import java.util.Optional;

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
import lombok.RequiredArgsConstructor;

@RequestMapping("/api/parada")
@RestController
@RequiredArgsConstructor
public class ParadaController {

	private final ParadaService paradaService;

	@PostMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> nuevaParada(@Valid @RequestBody Parada p, BindingResult br) {

		p.setId(null);
		ResponseEntity<?> response = null;

		if (br.hasErrors())
			response = Utils.obtenerErrores(br);
		else {
			paradaService.nuevaParada(p);
			response = ResponseEntity.status(HttpStatus.CREATED).body(p);
			// try {
			// parada = paradaService.nuevaParada(p);
			// response = ResponseEntity.status(HttpStatus.CREATED).body(parada);
			// }catch(DataIntegrityViolationException e) {
			// response = ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Nombre
			// Duplicado");
			// }
		}
		return response;
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> eliminarParada(@PathVariable String id) {
		if (paradaService.eliminarParada(Long.valueOf(id)))
			return ResponseEntity.status(HttpStatus.OK).body("Elemento parada eliminado.");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Elemento no encontrado.");
	}

	@PutMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> modificarParada(@Valid @RequestBody Parada p, BindingResult br) {

		ResponseEntity<?> response = null;

		if (br.hasErrors())
			response = Utils.obtenerErrores(br);
		else {
			Optional<Parada> op = paradaService.modificarParada(p);
			if (op.isEmpty())
				response = ResponseEntity.status(HttpStatus.NOT_FOUND).body("Elemento no encontrado");
			else
				response = ResponseEntity.status(HttpStatus.OK).body(op.get());
		}
		return response;
	}

	@GetMapping("listarAdmin")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public List<Parada> listarParadas() {
		return paradaService.listarParadas();
	}

	@GetMapping
	public List<ParadaDTO> listarParadasDTO() {
		return paradaService.listarParadas().stream().map(ParadaDTO::fromEntity).toList();
	}
}
