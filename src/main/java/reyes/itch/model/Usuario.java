package reyes.itch.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, length = 80)
	private String nombre;

	@Column(length = 100)
	private String apellidos;

	// Número de control (estudiantes) o RFC (docentes e invitados)
	@Column(length = 20, unique = true)
	private String numeroControl;

	@Column(length = 100)
	private String email;

	@Column(length = 20)
	private String telefono;

	@ManyToOne
	@JoinColumn(name = "tipo_usuario_id")
	private TipoUsuario tipoUsuario;

	private Integer estatus = 1; // 1 = activo, 0 = inactivo

	public String getNombreCompleto() {
		return apellidos == null || apellidos.isBlank() ? nombre : nombre + " " + apellidos;
	}

	// Nombre del tipo (ESTUDIANTE, DOCENTE...), o null si no tiene
	public String getNombreTipo() {
		return tipoUsuario == null ? null : tipoUsuario.getNombre();
	}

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

	public String getApellidos() {
		return apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	public String getNumeroControl() {
		return numeroControl;
	}

	public void setNumeroControl(String numeroControl) {
		this.numeroControl = numeroControl;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public TipoUsuario getTipoUsuario() {
		return tipoUsuario;
	}

	public void setTipoUsuario(TipoUsuario tipoUsuario) {
		this.tipoUsuario = tipoUsuario;
	}

	public Integer getEstatus() {
		return estatus;
	}

	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}
}