package reyes.itch.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import reyes.itch.dto.RegistroInvitado;
import reyes.itch.model.Autenticacion;
import reyes.itch.model.TipoUsuario;
import reyes.itch.model.Usuario;
import reyes.itch.repository.AutenticacionRepository;
import reyes.itch.repository.TipoUsuarioRepository;
import reyes.itch.repository.UsuarioRepository;

@Service
public class AutenticacionService {

	// RFC: 3 o 4 letras, 6 dígitos de fecha y 3 de homoclave (12 o 13 caracteres)
	private static final Pattern RFC = Pattern.compile("^[A-ZÑ&]{3,4}[0-9]{6}[A-Z0-9]{3}$");
	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	private final AutenticacionRepository autenticacionRepo;
	private final UsuarioRepository usuarioRepo;
	private final TipoUsuarioRepository tipoRepo;
	private final PasswordEncoder encoder;

	public AutenticacionService(AutenticacionRepository autenticacionRepo, UsuarioRepository usuarioRepo,
			TipoUsuarioRepository tipoRepo, PasswordEncoder encoder) {
		this.autenticacionRepo = autenticacionRepo;
		this.usuarioRepo = usuarioRepo;
		this.tipoRepo = tipoRepo;
		this.encoder = encoder;
	}

	/**
	 * Crea el usuario y su cuenta como INVITADO. Devuelve null si salió bien, o el
	 * mensaje de error.
	 */
	@Transactional
	public String registrarInvitado(RegistroInvitado r) {
		String nombre = limpiar(r.getNombre());
		String apellidos = limpiar(r.getApellidos());
		String rfc = limpiar(r.getRfc()).toUpperCase();
		String email = limpiar(r.getEmail());
		String telefono = limpiar(r.getTelefono());
		String password = r.getPassword() == null ? "" : r.getPassword();

		if (nombre.isBlank()) {
			return "Escribe tu nombre.";
		}
		if (!RFC.matcher(rfc).matches()) {
			return "El RFC no es válido (12 o 13 caracteres, por ejemplo XAXX010101000).";
		}
		if (!EMAIL.matcher(email).matches()) {
			return "Escribe un correo electrónico válido.";
		}
		if (password.length() < 8) {
			return "La contraseña debe tener al menos 8 caracteres.";
		}
		if (!password.equals(r.getConfirmar())) {
			return "Las contraseñas no coinciden.";
		}
		if (usuarioRepo.findByNumeroControlIgnoreCase(rfc).isPresent()
				|| autenticacionRepo.existsByUsernameIgnoreCase(rfc)) {
			return "Ya existe una cuenta con ese RFC.";
		}

		TipoUsuario invitado = tipoRepo.findByNombre("INVITADO").orElse(null);
		if (invitado == null) {
			return "El tipo de usuario INVITADO no está configurado. Contacta al administrador.";
		}

		Usuario u = new Usuario();
		u.setNombre(nombre);
		u.setApellidos(apellidos);
		u.setNumeroControl(rfc);
		u.setEmail(email);
		u.setTelefono(telefono);
		u.setTipoUsuario(invitado);
		u.setEstatus(1);
		usuarioRepo.save(u);

		Autenticacion a = new Autenticacion();
		a.setUsuario(u);
		a.setUsername(rfc);
		a.setPasswordHash(encoder.encode(password));
		a.setRol(invitado);
		a.setEstatus(1);
		a.setEstadoSolicitud("PENDIENTE");
		autenticacionRepo.save(a);
		return null;
	}

	@Transactional
	public void registrarAcceso(Integer autenticacionId) {
		autenticacionRepo.findById(autenticacionId).ifPresent(a -> {
			a.setUltimoAcceso(LocalDateTime.now());
			autenticacionRepo.save(a);
		});
	}

	/**
	 * Cambia el rol de la cuenta y del tipo del usuario (se mantienen
	 * sincronizados).
	 */
	@Transactional
	public String cambiarRol(Integer usuarioId, Integer nuevoTipoId) {
		Usuario u = usuarioRepo.findById(usuarioId).orElse(null);
		if (u == null) {
			return "El usuario no existe.";
		}
		TipoUsuario nuevoTipo = tipoRepo.findById(nuevoTipoId).orElse(null);
		if (nuevoTipo == null) {
			return "El tipo de usuario no existe.";
		}

		u.setTipoUsuario(nuevoTipo);
		usuarioRepo.save(u);

		autenticacionRepo.findByUsernameIgnoreCase(u.getNumeroControl()).ifPresent(a -> {
			a.setRol(nuevoTipo);
			autenticacionRepo.save(a);
		});
		return null;
	}

	public List<Autenticacion> pendientes() {
		return autenticacionRepo.findByEstadoSolicitud("PENDIENTE");
	}

	@Transactional
	public void resolverSolicitud(Integer autenticacionId, boolean aprobar) {
		autenticacionRepo.findById(autenticacionId).ifPresent(a -> {
			a.setEstadoSolicitud(aprobar ? "APROBADA" : "RECHAZADA");
			autenticacionRepo.save(a);
		});
	}

	private static String limpiar(String texto) {
		return texto == null ? "" : texto.trim();
	}
}