package com.web_service.usuario;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.springframework.beans.BeanUtils;

import com.web_service.lineaProduccion.LineaProduccion;
import com.web_service.usuario.UsuarioValidationGroups.CrearUsuario;
import com.web_service.usuario.UsuarioValidationGroups.ModificarUsuario;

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
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Clase que define al Usuario.
 * JPA la utiliza como entidad para gestionar la tabla de la base de datos que
 * almacena usuarios
 *
 * @author Rubén Lahoz Sánchez
 * @version 1.0, 2025-08-22
 *
 */

@Entity
@Table(name = " Usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Identificador único en la base de datos
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Null(message = "El id debe ser nulo al crear un nuevo usuario.", groups = CrearUsuario.class)
	@NotNull(message = "El id no puede ser nulo al modificar un usuario.", groups = ModificarUsuario.class)
	private Long id;

	/**
	 * Nombre del {@link Usuario}
	 */
	@Size(min = 5, max = 20, message = "Debe tener entre {min} y {max} caracteres.", groups = { CrearUsuario.class,
			ModificarUsuario.class })
	@NotNull(message = "El nombre no puede ser nulo.", groups = { CrearUsuario.class, ModificarUsuario.class })
	@NotBlank(message = "El nombre no puede estar vacío.", groups = { CrearUsuario.class, ModificarUsuario.class })
	@Column(nullable = false, unique = true)
	private String nombre;

	/**
	 * Descripción del {@link Usuario}.
	 */
	@Size(min = 5, max = 200, message = "Debe tener entre {min} y {max} caracteres.", groups = { CrearUsuario.class,
			ModificarUsuario.class })
	private String descripcion;

	/**
	 * email del usuario
	 */
	@Email
	@NotBlank(message = "El email no puede estar vacío.", groups = { CrearUsuario.class, ModificarUsuario.class })
	@NotNull(message = "El email no puede ser nulo.", groups = { CrearUsuario.class, ModificarUsuario.class })
	@Column(nullable = false, unique = true)
	@Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "El email no tiene un formato válido.", groups = {
			CrearUsuario.class,
			ModificarUsuario.class })
	private String email;

	/**
	 * Rol del usuari: {@link RolUsuario}
	 */
	@NotNull(message = "El rol no puede ser nulo.", groups = { CrearUsuario.class, ModificarUsuario.class })
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private RolUsuario rol;

	/**
	 * Línea de producción asignada: {@link LineaProduccion}
	 */
	// Solo para usuarios de línea: relación opcional
	@ManyToOne
	@JoinColumn(name = "linea_id", nullable = true)
	private LineaProduccion lineaAsignada;

	/**
	 * Password del {@link Usuario}.
	 * El password se cifra antes de guardarlo en la base de datos.
	 */
	@Column(nullable = false)
	@NotNull(message = "El password no puede ser nulo.", groups = CrearUsuario.class)
	@NotBlank(message = "El password no puede estar vacío.", groups = CrearUsuario.class)
	@Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[#?!@$%^&*-]).{8,}$", message = "El password debe tener al menos 8 caracteres, incluyendo una letra mayúscula, una letra minúscula y un carácter especial.", groups = {
			CrearUsuario.class, ModificarUsuario.class })
	private String password;

	/**
	 * Fecha de creación del {@link Usuario}
	 */
	@Column(name = "creado_en")
	private LocalDateTime fechaCreacion;

	/**
	 * Método para guardar la fecha de creación del {@link Usuario}
	 * Se llama antes de la inserción en la base de datos
	 */
	@PrePersist
	private void generarFechaCreacion() {
		this.fechaCreacion = LocalDateTime.now();
	}

	/**
	 * Método que comprueba que línea asignada no es null si {@link RolUsuario} es
	 * USUARIO_LINEA
	 * y que sí es null en cualquier otro rol
	 * Este método debe devolver cierto para poder guardar un registro en la base de
	 * datos.
	 *
	 * @return true si, rol = USUARIO_LINEA y lineaAsignada != null; false si rol !=
	 *         USUARIO_LINEA y lineaAsignada = NULL
	 */
	@AssertTrue(message = "Un USUARIO_LINEA debe tener una línea asignada.", groups = { CrearUsuario.class,
			ModificarUsuario.class })
	public boolean isLineaValida() {
		if (this.rol == RolUsuario.USUARIO_LINEA)
			return this.lineaAsignada != null;
		else
			return this.lineaAsignada == null;
	}

	public static Usuario ocultarPassword(Usuario usuario) {
		if (usuario == null)
			return null;
		Usuario copia = new Usuario();
		BeanUtils.copyProperties(usuario, copia);
		copia.setPassword("********");
		return copia;
	}

	public boolean isAdmin() {
		return this.rol == RolUsuario.ADMINISTRADOR;
	}

	public boolean isUsuarioLinea() {
		return this.rol == RolUsuario.USUARIO_LINEA;
	}

	public boolean isUsuarioAlmacen() {
		return this.rol == RolUsuario.USUARIO_ALMACEN;
	}
}
