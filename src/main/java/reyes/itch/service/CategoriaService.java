package reyes.itch.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import reyes.itch.model.Categoria;
import reyes.itch.repository.CategoriaRepository;

@Service
public class CategoriaService {

	private final CategoriaRepository repo;

	public CategoriaService(CategoriaRepository repo) {
		this.repo = repo;
	}

	public List<Categoria> listar() {
		return repo.findByEstatus(1);
	}

	public List<Categoria> buscarPorNombre(String nombre) {
		return repo.findByNombreContainingIgnoreCaseAndEstatus(nombre, 1);
	}

	public Optional<Categoria> buscarPorId(Integer id) {
		return repo.findByIdAndEstatus(id, 1);
	}

	public void guardar(Categoria c) {
		// Si es nueva y ya existe una con ese nombre, se reactiva en lugar de duplicar
		if (c.getId() == null) {
			Optional<Categoria> existente = repo.findByNombreIgnoreCase(c.getNombre());
			if (existente.isPresent()) {
				Categoria e = existente.get();
				e.setDescripcion(c.getDescripcion());
				e.setColorIdentificador(c.getColorIdentificador());
				e.setEstatus(1);
				repo.save(e);
				return;
			}
		}
		c.setEstatus(1);
		repo.save(c);
	}

	public void eliminar(Integer id) {
		repo.findById(id).ifPresent(c -> {
			c.setEstatus(0); // borrado logico
			repo.save(c);
		});
	}
}