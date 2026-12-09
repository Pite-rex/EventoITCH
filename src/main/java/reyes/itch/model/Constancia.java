package reyes.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "constancias", uniqueConstraints = @UniqueConstraint(columnNames = "inscripcion_id"))
public class Constancia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "inscripcion_id", nullable = false)
	private Inscripcion inscripcion;

	@ManyToOne
	@JoinColumn(name = "estudiante_id", nullable = false)
	private Usuario estudiante;

	@ManyToOne
	@JoinColumn(name = "evento_id", nullable = false)
	private Evento evento;

	@Column(nullable = false, unique = true, length = 20)
	private String folioUnico;

	private LocalDateTime fechaEmision;

	@Column(length = 200)
	private String urlDocumentoPDF; // nombre del archivo en la carpeta de constancias

	@Column(length = 30)
	private String plantillaUsada = "ESTANDAR";

	private Integer estatus = 1; // 1 = activo, 0 = inactivo

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Inscripcion getInscripcion() {
		return inscripcion;
	}

	public void setInscripcion(Inscripcion inscripcion) {
		this.inscripcion = inscripcion;
	}

	public Usuario getEstudiante() {
		return estudiante;
	}

	public void setEstudiante(Usuario estudiante) {
		this.estudiante = estudiante;
	}

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

	public String getFolioUnico() {
		return folioUnico;
	}

	public void setFolioUnico(String folioUnico) {
		this.folioUnico = folioUnico;
	}

	public LocalDateTime getFechaEmision() {
		return fechaEmision;
	}

	public void setFechaEmision(LocalDateTime fechaEmision) {
		this.fechaEmision = fechaEmision;
	}

	public String getUrlDocumentoPDF() {
		return urlDocumentoPDF;
	}

	public void setUrlDocumentoPDF(String urlDocumentoPDF) {
		this.urlDocumentoPDF = urlDocumentoPDF;
	}

	public String getPlantillaUsada() {
		return plantillaUsada;
	}

	public void setPlantillaUsada(String plantillaUsada) {
		this.plantillaUsada = plantillaUsada;
	}

	public Integer getEstatus() {
		return estatus;
	}

	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}
}