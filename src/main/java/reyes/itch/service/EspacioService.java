package reyes.itch.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reyes.itch.model.Espacio;
import reyes.itch.repository.EspacioRepository;

@Service
public class EspacioService {

	private final EspacioRepository repo;
	private final ArchivoService archivoService;

	public EspacioService(EspacioRepository repo, ArchivoService archivoService) {
		this.repo = repo;
		this.archivoService = archivoService;
	}

	public List<Espacio> listar() {
		return repo.findByEstatus(1);
	}

	public List<Espacio> buscarPorNombre(String nombre) {
		return repo.findByNombreContainingIgnoreCaseAndEstatus(nombre, 1);
	}

	public Optional<Espacio> buscarPorId(Integer id) {
		return repo.findByIdAndEstatus(id, 1);
	}

	//guarda el espacio imagen
	public void guardar(Espacio e, MultipartFile foto, boolean quitarFoto) throws IOException {
		// Foto que ya tenia (si se edita, o si se reactiva uno eliminado con el mismo
		// nombre)
		Espacio previo = (e.getId() != null) ? repo.findById(e.getId()).orElse(null)
				: repo.findByNombreIgnoreCase(e.getNombre()).orElse(null);
		String fotoActual = (previo != null) ? previo.getFotoLugar() : null;

		if (quitarFoto) {
			archivoService.eliminar(fotoActual);
			fotoActual = null;
		}

		if (foto != null && !foto.isEmpty()) {
			String nueva = archivoService.guardar(foto); // si el formato es inválido, lanza error antes de borrar
			archivoService.eliminar(fotoActual); // se borra la anterior
			fotoActual = nueva;
		}

		e.setFotoLugar(fotoActual);
		guardar(e);
	}

	public void guardar(Espacio e) {
		// Si es nuevo y ya existe uno con ese nombre, se reactiva en lugar de duplicar
		if (e.getId() == null) {
			Optional<Espacio> existente = repo.findByNombreIgnoreCase(e.getNombre());
			if (existente.isPresent()) {
				Espacio x = existente.get();
				x.setFotoLugar(e.getFotoLugar());
				x.setTipo(e.getTipo());
				x.setCapacidad(e.getCapacidad());
				x.setEsAlAireLibre(e.getEsAlAireLibre());
				x.setUbicacionFisica(e.getUbicacionFisica());
				x.setEstado(e.getEstado());
				x.setEstatus(1);
				repo.save(x);
				return;
			}
		}
		e.setEstatus(1);
		repo.save(e);
	}

	public void eliminar(Integer id) {
		repo.findById(id).ifPresent(e -> {
			archivoService.eliminar(e.getFotoLugar()); // borra la imagen de la carpeta
			e.setFotoLugar(null); // el registro ya no apunta a ella
			e.setEstatus(0); // borrado log
			repo.save(e);
		});
	}
}