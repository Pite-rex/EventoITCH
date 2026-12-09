package reyes.itch.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tipos_usuario")
public class TipoUsuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	// ESTUDIANTE, DOCENTE, INVITADO, ORGANIZADOR, ADMINISTRADOR
	@Column(nullable = false, unique = true, length = 30)
	private String nombre;

	@Column(length = 120)
	private String descripcion;

	private Integer estatus = 1; // 1 = activo, 0 = inactivo

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Integer getEstatus() {
		return estatus;
	}

	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}
}