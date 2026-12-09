package reyes.itch.model;

import jakarta.persistence.*;

@Entity
@Table(name = "eventos")
public class Evento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 150)
	private String titulo;

	@Column(length = 500)
	private String descripcion;

	@ManyToOne
	@JoinColumn(name = "categoria_id", nullable = false)
	private Categoria categoria;

	@ManyToOne
	@JoinColumn(name = "espacio_id", nullable = false)
	private Espacio espacio;

	@Column(length = 100)
	private String organizador;

	private Integer cupoMaximo;

	private Boolean esAlAireLibre = false;

	// PROGRAMADO, EN_RIESGO, MANTENIDO, REPROGRAMADO, CAMBIO_UBICACION, CANCELADO,
	// FINALIZADO
	@Column(length = 30)
	private String estado = "PROGRAMADO";

	private Integer porcentajeAsistenciaRequerido = 80; // 100, 90 u 80

	private Integer estatus = 1; // 1 = activo, 0 = inactivo

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public Espacio getEspacio() {
		return espacio;
	}

	public void setEspacio(Espacio espacio) {
		this.espacio = espacio;
	}

	public String getOrganizador() {
		return organizador;
	}

	public void setOrganizador(String organizador) {
		this.organizador = organizador;
	}

	public Integer getCupoMaximo() {
		return cupoMaximo;
	}

	public void setCupoMaximo(Integer cupoMaximo) {
		this.cupoMaximo = cupoMaximo;
	}

	public Boolean getEsAlAireLibre() {
		return esAlAireLibre;
	}

	public void setEsAlAireLibre(Boolean esAlAireLibre) {
		this.esAlAireLibre = esAlAireLibre;
	}

	public String getEstado() {
		return estado;
	}

	public Integer getPorcentajeAsistenciaRequerido() {
		return porcentajeAsistenciaRequerido;
	}

	public void setPorcentajeAsistenciaRequerido(Integer p) {
		this.porcentajeAsistenciaRequerido = p;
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