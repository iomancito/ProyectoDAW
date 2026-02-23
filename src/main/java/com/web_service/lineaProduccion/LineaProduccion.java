package com.web_service.lineaProduccion;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.web_service.nave.Nave;
import com.web_service.parada.Parada;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Entity
@Table(name = "lineaProduccion")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LineaProduccion implements Serializable{

	private static final long serialVersionUID = 1L;

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre no puede estar vacío.")
    @Column(nullable = false, unique = true)
    @Size(min = 3, max = 20, message = "Debe tener entre {min} y {max} caracteres.")
    private String nombre;
    
	@Column(name = "creado_en")
	private LocalDateTime fechaCreacion;
	
	@PrePersist
	private void generarFechaCreacion() {
		this.fechaCreacion = LocalDateTime.now();
	}

    // Relación unidireccional: cada línea tiene 0 o 1 parada asignada
    @ManyToOne()
    @NotNull
    //@ManyToOne(cascade = CascadeType.PERSIST) //para crear la parada con un String
    @JoinColumn(name = "parada_id")
    private Parada parada;
    
    // Relación unidireccional: cada línea tiene 0 o 1 naves asignada
    @ManyToOne()
    @NotNull
    //@ManyToOne(cascade = CascadeType.PERSIST) //para crear la nave con un String
    @JoinColumn(name = "nave_id")
    private Nave nave;
}
