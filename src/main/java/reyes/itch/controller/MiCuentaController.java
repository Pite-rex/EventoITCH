package reyes.itch.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import reyes.itch.model.Inscripcion;
import reyes.itch.model.Usuario;
import reyes.itch.security.Sesion;
import reyes.itch.security.UsuarioDetalle;
import reyes.itch.service.AgendaService;
import reyes.itch.service.AsistenciaService;
import reyes.itch.service.CodigoQrService;
import reyes.itch.service.ConstanciaService;
import reyes.itch.service.EventoService;
import reyes.itch.service.InscripcionService;
import reyes.itch.service.NotificacionService;
import reyes.itch.service.UsuarioService;

@Controller
@RequestMapping("/mis")
public class MiCuentaController {

	private final UsuarioService usuarioService;
	private final EventoService eventoService;
	private final AgendaService agendaService;
	private final InscripcionService inscripcionService;
	private final AsistenciaService asistenciaService;
	private final CodigoQrService codigoQrService;
	private final NotificacionService notificacionService;
	private final ConstanciaService constanciaService;

	public MiCuentaController(UsuarioService usuarioService, EventoService eventoService, AgendaService agendaService,
			InscripcionService inscripcionService, AsistenciaService asistenciaService, CodigoQrService codigoQrService,
			NotificacionService notificacionService, ConstanciaService constanciaService) {
		this.usuarioService = usuarioService;
		this.eventoService = eventoService;
		this.agendaService = agendaService;
		this.inscripcionService = inscripcionService;
		this.asistenciaService = asistenciaService;
		this.codigoQrService = codigoQrService;
		this.notificacionService = notificacionService;
		this.constanciaService = constanciaService;
	}

	/** El usuario (tabla Usuario) ligado a la cuenta con sesión iniciada. */
	private Usuario usuarioActual() {
		UsuarioDetalle d = Sesion.detalle();
		if (d == null) {
			return null;
		}
		return usuarioService.buscarPorNumeroControl(d.getUsername()).orElse(null);
	}

	@GetMapping("/eventos")
	public String eventos(Model model) {
		Usuario yo = usuarioActual();
		boolean esEstudiante = Sesion.tieneRol("ESTUDIANTE");
		model.addAttribute("esEstudiante", esEstudiante);
		model.addAttribute("eventos", eventoService.listar());

		java.util.Map<Integer, Inscripcion> mapaInscripciones = new java.util.HashMap<>();
		if (yo != null) {
			for (Inscripcion ins : inscripcionService.delEstudiante(yo.getId())) {
				if (ins.getEvento() != null) {
					mapaInscripciones.put(ins.getEvento().getId(), ins);
				}
			}
		}
		model.addAttribute("mapaInscripciones", mapaInscripciones);
		return "mis/eventos";
	}

	@PostMapping("/inscribirme/{eventoId}")
	public String inscribirme(@PathVariable Integer eventoId, RedirectAttributes ra) {
		Usuario yo = usuarioActual();
		if (yo == null || !(Sesion.tieneRol("ESTUDIANTE") || Sesion.tieneRol("INVITADO"))) {
			ra.addFlashAttribute("error", "Solo los ESTUDIANTES e INVITADOS pueden inscribirse "
					+ "por su cuenta. Los DOCENTES son inscritos por el ORGANIZADOR del evento.");
			return "redirect:/mis/eventos";
		}
		try {
			Inscripcion i = inscripcionService.inscribir(eventoId, yo.getId());
			ra.addFlashAttribute("mensaje", "INSCRITO".equals(i.getEstado()) ? "Tu inscripción quedó confirmada."
					: "El evento ya no tiene lugares. Quedaste en la lista de espera.");
		} catch (IllegalArgumentException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/mis/eventos";
	}

	@GetMapping("/inscripciones")
	public String inscripciones(Model model) {
		Usuario yo = usuarioActual();
		model.addAttribute("inscripciones", yo == null ? List.of() : inscripcionService.delEstudiante(yo.getId()));
		return "mis/inscripciones";
	}

	@GetMapping("/qr/{inscripcionId}")
	public String qr(@PathVariable Integer inscripcionId, Model model) {
		Usuario yo = usuarioActual();
		Inscripcion i = inscripcionService.buscarPorId(inscripcionId).orElse(null);
		if (yo == null || i == null || !i.getEstudiante().getId().equals(yo.getId())) {
			model.addAttribute("error", "No puedes ver el QR de otra persona.");
			return "qr/ver";
		}
		try {
			model.addAttribute("qr", codigoQrService.obtenerOCrear(inscripcionId));
		} catch (IllegalArgumentException ex) {
			model.addAttribute("error", ex.getMessage());
		}
		return "qr/ver";
	}

	@GetMapping("/constancia/{inscripcionId}")
	public String constancia(@PathVariable Integer inscripcionId, Model model) {
		Usuario yo = usuarioActual();
		Inscripcion i = inscripcionService.buscarPorId(inscripcionId).orElse(null);
		if (yo == null || i == null || !i.getEstudiante().getId().equals(yo.getId())) {
			model.addAttribute("error", "No puedes ver la constancia de otra persona.");
			return "mis/constancia";
		}
		try {
			model.addAttribute("constancia", constanciaService.obtenerOGenerar(inscripcionId));
			model.addAttribute("inscripcionId", inscripcionId);
		} catch (Exception ex) {
			model.addAttribute("error", ex.getMessage());
		}
		return "mis/constancia";
	}

	@GetMapping("/constancia/{inscripcionId}/archivo")
	public ResponseEntity<Resource> archivoConstancia(@PathVariable Integer inscripcionId,
			@RequestParam(defaultValue = "false") boolean descargar) throws IOException {
		Usuario yo = usuarioActual();
		Inscripcion i = inscripcionService.buscarPorId(inscripcionId).orElse(null);
		if (yo == null || i == null || !i.getEstudiante().getId().equals(yo.getId())) {
			return ResponseEntity.status(403).build();
		}
		byte[] datos = constanciaService.leerArchivo(inscripcionId);
		String disposicion = (descargar ? "attachment" : "inline") + "; filename=constancia.pdf";
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION, disposicion).body(new ByteArrayResource(datos));
	}

	@GetMapping("/asistencia")
	public String asistencia(@RequestParam(required = false) Integer eventoId, Model model) {
		Usuario yo = usuarioActual();
		List<Inscripcion> mias = yo == null ? List.of() : inscripcionService.delEstudiante(yo.getId());
		model.addAttribute("inscripciones", mias);
		model.addAttribute("eventoId", eventoId);

		if (eventoId != null && yo != null) {
			Inscripcion i = inscripcionService.buscarPorEventoYEstudiante(eventoId, yo.getId()).orElse(null);
			if (i != null) {
				List<LocalDate> dias = agendaService.diasDelEvento(eventoId);
				model.addAttribute("evento", i.getEvento());
				model.addAttribute("dias", dias);
				model.addAttribute("fila", asistenciaService.matriz(eventoId, dias, false, false).stream()
						.filter(f -> f.getInscripcion().getId().equals(i.getId())).findFirst().orElse(null));
			}
		}
		return "mis/asistencia";
	}

	@GetMapping("/notificaciones")
	public String notificaciones(Model model) {
		Usuario yo = usuarioActual();
		model.addAttribute("notificaciones", yo == null ? List.of() : notificacionService.buscar(yo.getId(), null));
		return "mis/notificaciones";
	}

	@GetMapping("/notificaciones/leer/{id}")
	public String leerNotificacion(@PathVariable Integer id) {
		Usuario yo = usuarioActual();
		if (yo != null) {
			notificacionService.buscar(yo.getId(), null).stream().filter(n -> n.getId().equals(id)).findFirst()
					.ifPresent(n -> notificacionService.marcarLeida(id));
		}
		return "redirect:/mis/notificaciones";
	}
}