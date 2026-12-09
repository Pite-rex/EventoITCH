package reyes.itch.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import jakarta.annotation.PostConstruct;

@Service
public class ArchivoService {

	private static final Set<String> EXTENSIONES = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

	private final Path carpeta;

	public ArchivoService(@Value("${app.ruta.imagenes}") String ruta) {
		this.carpeta = Paths.get(ruta).toAbsolutePath().normalize();
	}

	// Crea la carpeta al iniciar la aplicación (si no existe)
	@PostConstruct
	public void init() throws IOException {
		Files.createDirectories(carpeta);
	}

	public Path getCarpeta() {
		return carpeta;
	}

	/**
	 * Guarda la imagen y devuelve el nombre final (agrega 01, 02... si ya existe).
	 */
	public String guardar(MultipartFile archivo) throws IOException {
		String original = archivo.getOriginalFilename();
		if (original == null || original.isBlank()) {
			throw new IllegalArgumentException("El archivo no tiene nombre.");
		}

		String nombre = Paths.get(original).getFileName().toString().replaceAll("[^A-Za-z0-9._-]", "_");

		int punto = nombre.lastIndexOf('.');
		if (punto <= 0) {
			throw new IllegalArgumentException("El archivo debe ser una imagen (jpg, png, gif o webp).");
		}
		String base = nombre.substring(0, punto);
		String ext = nombre.substring(punto).toLowerCase();
		if (!EXTENSIONES.contains(ext)) {
			throw new IllegalArgumentException("Formato no permitido. Usa jpg, png, gif o webp.");
		}

		String candidato = base + ext;
		int n = 1;
		while (Files.exists(carpeta.resolve(candidato))) {
			candidato = base + String.format("%02d", n) + ext;
			n++;
		}

		Files.copy(archivo.getInputStream(), carpeta.resolve(candidato));
		return candidato;
	}

	/** Borra la imagen de la carpeta (si existe y es un archivo). */
	public void eliminar(String nombre) {
		if (nombre == null || nombre.isBlank()) {
			return;
		}
		try {
			Path archivo = carpeta.resolve(Paths.get(nombre).getFileName().toString());
			if (Files.isRegularFile(archivo)) {
				Files.deleteIfExists(archivo);
			}
		} catch (IOException e) {
			System.err.println("No se pudo eliminar la imagen: " + e.getMessage());
		}
	}
}