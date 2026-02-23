package com.web_service.log;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "log")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogEntity implements Serializable{

	private static final long serialVersionUID = 1L;
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    private LocalDateTime fecha;
    
    @NotBlank
    private String usuario;
    
    @NotBlank
    private String rol;
    
    @NotBlank
    private String ip;
    
    @NotBlank
    private String accion;
    
    @Column(length = 2000)
    private String recurso;

    @Column(length = 2000)
    private String estadoInicial;
    
    @Column(length = 2000)
    private String estadoFinal;
    
    @NotNull
    private boolean resultado;

	public LogEntity(String usuario, String rol, String ip,
			String accion, String recurso, String estadoInicial, String estadoFinal, boolean resultado) {
		this.fecha = LocalDateTime.now();
		this.usuario = usuario;
		this.accion = accion;
		this.rol = rol;
		this.ip = ip;
		this.recurso = recurso;
		this.estadoInicial = estadoInicial;
		this.estadoFinal = estadoFinal;
		this.resultado = resultado;
	}
	

}
