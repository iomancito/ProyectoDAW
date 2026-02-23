package com.web_service.material;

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

@RestController
@RequestMapping("/api/material")
@RequiredArgsConstructor
public class MaterialController {

	private final MaterialService materialService;

	@PostMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> nuevoMaterial(@Valid @RequestBody Material m, BindingResult br) {
		ResponseEntity<?> response = null;
		m.setId(null);

		if (br.hasErrors())
			response = ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Utils.obtenerErrores(br));
		else {
			Material material = materialService.nuevoMaterial(m);
			response = ResponseEntity.status(HttpStatus.OK).body(material);
		}
		return response;
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> eliminarmaterial(@PathVariable String id) {
		if (materialService.eliminarMaterial(Long.valueOf(id)))
			return ResponseEntity.status(HttpStatus.OK).body("Material eliminado.");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("{error:Material no encontrado}");
	}

	@PutMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	public ResponseEntity<?> modificarmaterial(@Valid @RequestBody Material m, BindingResult br) {
		ResponseEntity<?> response = null;

		if (br.hasErrors())
			response = Utils.obtenerErrores(br);
		else {
			Optional<Material> mat = materialService.modificarMaterial(m);
			if (mat.isEmpty())
				response = ResponseEntity.status(HttpStatus.NOT_FOUND).body("{error:Material no encontrado}");
			else
				response = ResponseEntity.status(HttpStatus.OK).body(mat.get());
		}

		return response;
	}

	@GetMapping
	public Iterable<Material> listarMateriales() {
		return materialService.listarMaterial();
	}

	@GetMapping("/referencia/{ref}")
	public Iterable<Material> listarMaterialesReferencia(@PathVariable String ref) {
		return materialService.buscarMaterialReferencia(ref);
	}

	@GetMapping("/nombre/{nom}")
	public Iterable<Material> listarMaterialesNombre(@PathVariable String nom) {
		return materialService.buscarMaterialNombre(nom);
	}

	@GetMapping("/descripcion/{des}")
	public Iterable<Material> listarMaterialesDescripcion(@PathVariable String des) {
		return materialService.buscarMaterialDescripcion(des);
	}
}
