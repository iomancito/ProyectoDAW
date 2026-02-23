package com.web_service.material;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "Material")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Material implements Serializable{
	
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true)
	@NotBlank(message = "La referencia no puede estar vacía.")
	@Size(min = 3, max = 50, message = "Debe tener entre {min} y {max} caracteres.")
	private String referencia;
	private String nombre;
	private String descripcion;
	private String ubicacion;
	
	@Column(name = "creado_en")
	private LocalDateTime fechaCreacion;
	
   @PrePersist
    private void generarFechaCreacion() {
        this.fechaCreacion = LocalDateTime.now();
        normalizarCampos();
    }

    @PreUpdate
    private void normalizarAntesDeActualizar() {
        normalizarCampos();
    }

    // 👇 Setter que siempre convierte a mayúsculas
    public void setUbicacion(String ubicacion) {
        this.ubicacion = (ubicacion != null) ? ubicacion.toUpperCase() : null;
    }

    // 👇 Método común para garantizar consistencia
    private void normalizarCampos() {
        if (this.ubicacion != null) {
            this.ubicacion = this.ubicacion.toUpperCase();
        }
    }
}
