package com.web_service.pedidos;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import com.web_service.lineaProduccion.LineaProduccion;
import com.web_service.material.Material;
import com.web_service.parada.Parada;
import com.web_service.usuario.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Entity
@Table(name = "pedido")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pedido implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación con Material
    @ManyToOne(optional = false) // un pedido siempre necesita un material
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(nullable = false)
    @Min(1)
    @Max(11)
    private Integer cantidad;

    // Relación con Línea de Producción
    @ManyToOne(optional = false)
    @JoinColumn(name = "linea_id", nullable = false)
    private LineaProduccion lineaProduccion;

    // Relación con Parada
    @ManyToOne
    @JoinColumn(name = "parada_id")
    private Parada parada;

    // Relación con Usuario
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPedido estado;
    
    public boolean puedeBorrarPedido(Usuario user) {
        return user.isAdmin()
            || (Objects.equals(this.getLineaProduccion().getId(), user.getLineaAsignada().getId())
            	&& (user.getLineaAsignada() != null && this.getLineaProduccion() != null));
    }
    
    @PrePersist
    private void prePersist() {
        this.fecha = LocalDateTime.now();
    }
    
    public Long getUserId() {
		return this.usuario != null ? this.usuario.getId() : null;
	}
}
