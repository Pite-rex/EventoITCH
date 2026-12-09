package reyes.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "inscripciones", uniqueConstraints = @UniqueConstraint(columnNames = { "evento_id", "estudiante_id" }))
public class Inscripcion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "evento_id", nullable = false)
	private Evento evento;

	@ManyToOne
	@JoinColumn(name = "estudiante_id", nullable = false)
	private Usuario estudiante;

	private LocalDateTime fechaInscripcion;

	// INSCRITO, CANCELADO, EN_LISTA_ESPERA
	@Column(length = 20)
	private String estado = "INSCRITO";

	private Integer estatus = 1; // 1 = activo, 0 = inactivo

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

	public Usuario getEstudiante() {
		return estudiante;
	}

	public void setEstudiante(Usuario estudiante) {
		this.estudiante = estudiante;
	}

	public LocalDateTime getFechaInscripcion() {
		return fechaInscripcion;
	}

	public void setFechaInscripcion(LocalDateTime fechaInscripcion) {
		this.fechaInscripcion = fechaInscripcion;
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