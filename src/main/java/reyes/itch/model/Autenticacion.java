package reyes.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "autenticaciones", uniqueConstraints = @UniqueConstraint(columnNames = "usuario_id"))
public class Autenticacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "usuario_id", nullable = false)
	private Usuario usuario;

	// Número de control (estudiantes) o RFC (docentes e invitados)
	@Column(nullable = false, unique = true, length = 40)
	private String username;

	// Contraseña cifrada con BCrypt (nunca en texto plano)
	@Column(nullable = false, length = 100)
	private String passwordHash;

	// El rol es la llave foránea (el campo en verde del pizarrón)
	@ManyToOne
	@JoinColumn(name = "rol_id", nullable = false)
	private TipoUsuario rol;

	@Column(length = 20)
	private String estadoSolicitud = "APROBADA"; // PENDIENTE, APROBADA, RECHAZADA

	private LocalDateTime ultimoAcceso;

	private Integer estatus = 1; // 1 = activo, 0 = inactivo

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public TipoUsuario getRol() {
		return rol;
	}

	public void setRol(TipoUsuario rol) {
		this.rol = rol;
	}

	public String getEstadoSolicitud() {
		return estadoSolicitud;
	}

	public void setEstadoSolicitud(String estadoSolicitud) {
		this.estadoSolicitud = estadoSolicitud;
	}

	public LocalDateTime getUltimoAcceso() {
		return ultimoAcceso;
	}

	public void setUltimoAcceso(LocalDateTime ultimoAcceso) {
		this.ultimoAcceso = ultimoAcceso;
	}

	public Integer getEstatus() {
		return estatus;
	}

	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}

}