package reyes.itch.model;

import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(name = "dias_excepcionales", uniqueConstraints = @UniqueConstraint(columnNames = "fecha"))
public class DiaExcepcional {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private LocalDate fecha;

	@Column(length = 200)
	private String motivo;

	private Integer estatus = 1; // 1 = activo, 0 = inactivo

	// Getters y setters
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate fecha) {
		this.fecha = fecha;
	}

	public String getMotivo() {
		return motivo;
	}

	public void setMotivo(String motivo) {
		this.motivo = motivo;
	}

	public Integer getEstatus() {
		return estatus;
	}

	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}
}