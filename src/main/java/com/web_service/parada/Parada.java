package com.web_service.parada;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "Parada")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Parada implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "El nombre no puede estar vacío.")    
    @Size(min = 3, max = 20, message ="Debe tener entre {min} y {max} caracteres.")
    private String nombre;
    
	@Column(name = "creado_en")
	private LocalDateTime fechaCreacion;
	
	@PrePersist
	private void generarFechaCreacion() {
		this.fechaCreacion = LocalDateTime.now();
	}
}