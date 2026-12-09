package reyes.itch.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import reyes.itch.service.ArchivoService;

@Controller
public class ImagenController {

    private final ArchivoService archivoService;

    public ImagenController(ArchivoService archivoService) {
        this.archivoService = archivoService;
    }

    @GetMapping("/imagenes/{nombreImagen:.+}")
    public ResponseEntity<Resource> verImagen(@PathVariable String nombreImagen) throws IOException {

        Path carpeta = archivoService.getCarpeta();
        // getFileName() evita que alguien pida rutas como ../../algo
        Path ruta = carpeta.resolve(Paths.get(nombreImagen).getFileName().toString());

        // Si no existe, intenta con la imagen por defecto
        if (!Files.isRegularFile(ruta)) {
            ruta = carpeta.resolve("noImagen.jpg");
            if (!Files.isRegularFile(ruta)) {
                return ResponseEntity.notFound().build();
            }
        }

        String tipo = Files.probeContentType(ruta);
        MediaType mediaType = (tipo != null)
                ? MediaType.parseMediaType(tipo)
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(new UrlResource(ruta.toUri()));
    }
}