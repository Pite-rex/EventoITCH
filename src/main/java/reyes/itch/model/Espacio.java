package reyes.itch.model;

import jakarta.persistence.*;

@Entity
@Table(name = "espacios")
public class Espacio {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 100)
	private String nombre;

	@Column(length = 255)
	private String fotoLugar;

	@Column(length = 30)
	private String tipo; // AULA, AUDITORIO, CANCHA, LABORATORIO

	private Integer capacidad;

	private Boolean esAlAireLibre = false;

	@Column(length = 255)
	private String ubicacionFisica;

	@Column(length = 30)
	private String estado = "DISPONIBLE"; // DISPONIBLE, MANTENIMIENTO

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

	public String getFotoLugar() {
		return fotoLugar;
	}

	public void setFotoLugar(String fotoLugar) {
		this.fotoLugar = fotoLugar;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public Integer getCapacidad() {
		return capacidad;
	}

	public void setCapacidad(Integer capacidad) {
		this.capacidad = capacidad;
	}

	public Boolean getEsAlAireLibre() {
		return esAlAireLibre;
	}

	public void setEsAlAireLibre(Boolean esAlAireLibre) {
		this.esAlAireLibre = esAlAireLibre;
	}

	public String getUbicacionFisica() {
		return ubicacionFisica;
	}

	public void setUbicacionFisica(String ubicacionFisica) {
		this.ubicacionFisica = ubicacionFisica;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Integer getEstatus() {
		return estatus;
	}

	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}
}