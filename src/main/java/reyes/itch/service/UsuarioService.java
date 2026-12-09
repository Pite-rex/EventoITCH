package reyes.itch.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import reyes.itch.model.Usuario;
import reyes.itch.repository.UsuarioRepository;

@Service
public class UsuarioService {

	private final UsuarioRepository repo;

	public UsuarioService(UsuarioRepository repo) {
		this.repo = repo;
	}

	public List<Usuario> listar() {
		return repo.findByEstatus(1);
	}

	public List<Usuario> listarEstudiantes() {
		return repo.findByTipoUsuarioNombreAndEstatus("ESTUDIANTE", 1);
	}

	/** Docentes e invitados: a quienes el organizador puede inscribir. */
	public List<Usuario> listarParticipantesExternos() {
		return repo.findByTipoUsuarioNombreNotAndEstatus("ESTUDIANTE", 1).stream()
				.filter(u -> u.getNombreTipo() == null
						|| !"ADMINISTRADOR".equals(u.getNombreTipo()) && !"ORGANIZADOR".equals(u.getNombreTipo()))
				.toList();
	}

	public Optional<Usuario> buscarPorId(Integer id) {
		return repo.findByIdAndEstatus(id, 1);
	}

	public Optional<Usuario> buscarPorNumeroControl(String numeroControl) {
		return repo.findByNumeroControlIgnoreCase(numeroControl);
	}
}