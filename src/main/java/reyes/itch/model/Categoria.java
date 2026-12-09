package reyes.itch.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias")
public class Categoria {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 80)
	private String nombre;

	@Column(length = 255)
	private String descripcion;

	@Column(length = 20)
	private String colorIdentificador;

	private Integer estatus = 1; // 1 = activo, 0 = inactivo

	// Getters y setters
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

	public String getColorIdentificador() {
		return colorIdentificador;
	}

	public void setColorIdentificador(String c) {
		this.colorIdentificador = c;
	}

	public Integer getEstatus() {
		return estatus;
	}

	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}
}