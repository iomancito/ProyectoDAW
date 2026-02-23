package com.web_service.nave;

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

@RequestMapping("/api/nave")
@RestController
public class NaveController {

	@Autowired
	private NaveService naveService;
	
	@PostMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> nuevaNave(@Valid @RequestBody Nave n, BindingResult br){
		n.setId(null);
		ResponseEntity<?> response = null;
		Nave nave = null;
		
		if(br.hasErrors())
			response = Utils.obtenerErrores(br);
		else {
			nave = naveService.nuevaNave(n);
			response = ResponseEntity.status(HttpStatus.CREATED).body(nave);
		}
		return response;
	}
	
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> eliminarNave(@PathVariable String id){
		if(naveService.eliminarNave(Long.valueOf(id)))
				return ResponseEntity.status(HttpStatus.OK).body("Elemento nave eliminado.");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Elemento no encontrado.");
	}
	
	@PutMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> modificarnave(@Valid @RequestBody Nave n, BindingResult br){
		
		ResponseEntity<?> response = null;
		
		if(br.hasErrors())
			response = Utils.obtenerErrores(br);
		else {
			Optional<Nave> on = naveService.modificarNave(n);
			if(on.isEmpty()) response = ResponseEntity.status(HttpStatus.NOT_FOUND).body("Elemento no encontrado.");
			else response = ResponseEntity.status(HttpStatus.OK).body(on.get());
		}
		return response;
	}
	
	@GetMapping
	public Iterable<Nave> listarNaves(){
		return naveService.listarNaves();
	}
}
