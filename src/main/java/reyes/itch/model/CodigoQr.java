package reyes.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "codigos_qr", uniqueConstraints = @UniqueConstraint(columnNames = "inscripcion_id"))
public class CodigoQr {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "inscripcion_id", nullable = false)
	private Inscripcion inscripcion;

	@Column(nullable = false, unique = true, length = 64)
	private String codigoHash;

	// Imagen PNG en formato data:image/png;base64,...
	@Column(columnDefinition = "LONGTEXT")
	private String qrImagenBase64Url;

	private LocalDateTime fechaGeneracion;

	private LocalDateTime fechaExpiracion;

	// Se marca al usarse por primera vez (el control por día lo lleva Asistencia)
	private Boolean fueUsado = false;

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

	public String getCodigoHash() {
		return codigoHash;
	}

	public void setCodigoHash(String codigoHash) {
		this.codigoHash = codigoHash;
	}

	public String getQrImagenBase64Url() {
		return qrImagenBase64Url;
	}

	public void setQrImagenBase64Url(String qrImagenBase64Url) {
		this.qrImagenBase64Url = qrImagenBase64Url;
	}

	public LocalDateTime getFechaGeneracion() {
		return fechaGeneracion;
	}

	public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
		this.fechaGeneracion = fechaGeneracion;
	}

	public LocalDateTime getFechaExpiracion() {
		return fechaExpiracion;
	}

	public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
		this.fechaExpiracion = fechaExpiracion;
	}

	public Boolean getFueUsado() {
		return fueUsado;
	}

	public void setFueUsado(Boolean fueUsado) {
		this.fueUsado = fueUsado;
	}

	public Integer getEstatus() {
		return estatus;
	}

	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}
}