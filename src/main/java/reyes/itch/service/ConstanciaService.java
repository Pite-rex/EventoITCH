package reyes.itch.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lowagie.text.Chunk;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import reyes.itch.model.Constancia;
import reyes.itch.model.Evento;
import reyes.itch.model.Inscripcion;
import reyes.itch.model.Usuario;
import reyes.itch.repository.AsistenciaRepository;
import reyes.itch.repository.ConstanciaRepository;

@Service
public class ConstanciaService {

	@Value("${app.ruta.constancias:C:/eventoitch/constancias/}")
	private String rutaConstancias;

	private final ConstanciaRepository repo;
	private final InscripcionService inscripcionService;
	private final AgendaService agendaService;
	private final AsistenciaRepository asistenciaRepo;
	private final PdfBaseService pdfBaseService;

	public ConstanciaService(ConstanciaRepository repo, InscripcionService inscripcionService,
			AgendaService agendaService, AsistenciaRepository asistenciaRepo, PdfBaseService pdfBaseService) {
		this.repo = repo;
		this.inscripcionService = inscripcionService;
		this.agendaService = agendaService;
		this.asistenciaRepo = asistenciaRepo;
		this.pdfBaseService = pdfBaseService;
	}

	/**
	 * Porcentaje de asistencia de la inscripción, sobre los días de la agenda del
	 * evento.
	 */
	public int calcularPorcentaje(Integer eventoId, Integer inscripcionId) {
		List<LocalDate> dias = agendaService.diasDelEvento(eventoId);
		if (dias.isEmpty()) {
			return 0;
		}
		long asistio = asistenciaRepo.countByInscripcionIdAndEstatus(inscripcionId, 1);
		return (int) Math.round(asistio * 100.0 / dias.size());
	}

	/**
	 * Devuelve la constancia (la reutiliza si ya existe, o la genera). Lanza error
	 * si no alcanza el %.
	 */
	@Transactional
	public Constancia obtenerOGenerar(Integer inscripcionId) throws DocumentException, IOException {
		Inscripcion ins = inscripcionService.buscarPorId(inscripcionId)
				.orElseThrow(() -> error("La inscripción no existe."));
		if (!"INSCRITO".equals(ins.getEstado())) {
			throw error("Solo las personas inscritas pueden generar su constancia.");
		}

		Evento evento = ins.getEvento();
		int requerido = (evento.getPorcentajeAsistenciaRequerido() == null) ? 80
				: evento.getPorcentajeAsistenciaRequerido();
		int porcentaje = calcularPorcentaje(evento.getId(), inscripcionId);

		Constancia existente = repo.findByInscripcionId(inscripcionId).orElse(null);
		if (existente != null && Integer.valueOf(1).equals(existente.getEstatus())) {
			return existente; // ya se había generado
		}

		if (porcentaje < requerido) {
			throw error("Tu asistencia es de " + porcentaje + "% y se requiere al menos " + requerido
					+ "% para obtener la constancia.");
		}

		String folio = generarFolio();
		byte[] pdf = construirPdf(ins, porcentaje, folio);

		Path carpeta = Paths.get(rutaConstancias);
		Files.createDirectories(carpeta);
		Path archivo = carpeta.resolve(folio + ".pdf");
		Files.write(archivo, pdf);

		Constancia c = (existente != null) ? existente : new Constancia();
		c.setInscripcion(ins);
		c.setEstudiante(ins.getEstudiante());
		c.setEvento(evento);
		c.setFolioUnico(folio);
		c.setFechaEmision(LocalDateTime.now());
		c.setUrlDocumentoPDF(archivo.getFileName().toString());
		c.setPlantillaUsada("ESTANDAR");
		c.setEstatus(1);
		return repo.save(c);
	}

	/** El PDF de la constancia de esta inscripción (debe existir ya). */
	public byte[] leerArchivo(Integer inscripcionId) throws IOException {
		Constancia c = repo.findByInscripcionId(inscripcionId).filter(x -> Integer.valueOf(1).equals(x.getEstatus()))
				.orElseThrow(() -> error("Aún no se ha generado esta constancia."));
		return Files.readAllBytes(Paths.get(rutaConstancias, c.getUrlDocumentoPDF()));
	}

	private String generarFolio() {
		long total = repo.count() + 1;
		return "ITCH-" + LocalDate.now().getYear() + "-" + String.format("%05d", total);
	}

	private byte[] construirPdf(Inscripcion ins, int porcentaje, String folio) throws DocumentException, IOException {
		Usuario estudiante = ins.getEstudiante();
		Evento evento = ins.getEvento();

		return pdfBaseService.generar("Constancia de participación", documento -> {
			documento.add(new Paragraph(" "));

			Font fontTitulo = new Font(Font.HELVETICA, 16, Font.BOLD);
			Paragraph titulo = new Paragraph("CONSTANCIA DE PARTICIPACIÓN", fontTitulo);
			titulo.setAlignment(Element.ALIGN_CENTER);
			documento.add(titulo);
			documento.add(new Paragraph(" "));

			Font normal = new Font(Font.HELVETICA, 12);
			Font negritas = new Font(Font.HELVETICA, 12, Font.BOLD);

			Paragraph cuerpo = new Paragraph();
			cuerpo.setAlignment(Element.ALIGN_JUSTIFIED);
			cuerpo.setLeading(18f);
			cuerpo.add(new Chunk("El Instituto Tecnológico de Chilpancingo otorga la presente constancia a ", normal));
			cuerpo.add(new Chunk(estudiante.getNombreCompleto().toUpperCase(), negritas));
			cuerpo.add(new Chunk(" por su participación en el evento \"" + evento.getTitulo()
					+ "\", con un porcentaje de asistencia del " + porcentaje + "%.", normal));
			documento.add(cuerpo);
			documento.add(new Paragraph(" "));

			documento.add(new Paragraph("Folio: " + folio, normal));
			documento.add(new Paragraph("Fecha de emisión: " + LocalDate.now(), normal));
			documento.add(new Paragraph(" "));
			documento.add(new Paragraph(" "));

			Paragraph firma = new Paragraph("_______________________\nOrganizador del evento", normal);
			firma.setAlignment(Element.ALIGN_CENTER);
			documento.add(firma);
		});
	}

	private static IllegalArgumentException error(String mensaje) {
		return new IllegalArgumentException(mensaje);
	}
}