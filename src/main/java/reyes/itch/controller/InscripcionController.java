package reyes.itch.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reyes.itch.model.Inscripcion;
import reyes.itch.service.EventoService;
import reyes.itch.service.InscripcionService;
import reyes.itch.service.UsuarioService;

@Controller
@RequestMapping("/inscripcion")
public class InscripcionController {

	private final InscripcionService service;
	private final EventoService eventoService;
	private final UsuarioService usuarioService;

	public InscripcionController(InscripcionService service, EventoService eventoService,
			UsuarioService usuarioService) {
		this.service = service;
		this.eventoService = eventoService;
		this.usuarioService = usuarioService;
	}

	@GetMapping("/listar")
	public String listar(@RequestParam(required = false) Integer eventoId,
			@RequestParam(required = false) String estado, @RequestParam(required = false) String estudiante,
			Model model) {
		model.addAttribute("inscripciones", service.buscar(eventoId, estado, estudiante));
		model.addAttribute("eventos", eventoService.listar());
		model.addAttribute("eventoId", eventoId);
		model.addAttribute("estadoSel", estado);

		// Resumen de cupo cuando se filtra por un evento
		if (eventoId != null) {
			eventoService.buscarPorId(eventoId).ifPresent(e -> {
				model.addAttribute("eventoSel", e);
				model.addAttribute("totalInscritos", service.contar(eventoId, "INSCRITO"));
				model.addAttribute("totalEspera", service.contar(eventoId, "EN_LISTA_ESPERA"));
			});
		}
		return "inscripcion/listar";
	}

	@GetMapping("/crear")
	public String crear(@RequestParam(required = false) Integer eventoId, Model model) {
		cargarFormulario(model, eventoId, null);
		return "inscripcion/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@RequestParam Integer eventoId, @RequestParam Integer estudianteId, Model model,
			RedirectAttributes ra) {
		try {
			Inscripcion i = service.inscribir(eventoId, estudianteId);
			String nombre = i.getEstudiante().getNombreCompleto();
			ra.addFlashAttribute("mensaje", "INSCRITO".equals(i.getEstado()) ? "Inscripción confirmada: " + nombre + "."
					: "El evento ya no tiene lugares: " + nombre + " quedó en la lista de espera.");
			return "redirect:/inscripcion/listar?eventoId=" + eventoId;
		} catch (IllegalArgumentException ex) {
			model.addAttribute("error", ex.getMessage());
			cargarFormulario(model, eventoId, estudianteId);
			return "inscripcion/formulario";
		}
	}

	@GetMapping("/cancelar/{id}")
	public String cancelar(@PathVariable Integer id, @RequestParam(required = false) Integer eventoId,
			RedirectAttributes ra) {
		ra.addFlashAttribute("mensaje", mensajeCancelacion(service.cancelar(id), "Inscripción cancelada."));
		return volver(eventoId);
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, @RequestParam(required = false) Integer eventoId,
			RedirectAttributes ra) {
		ra.addFlashAttribute("mensaje", mensajeCancelacion(service.eliminar(id), "Inscripción eliminada."));
		return volver(eventoId);
	}

	private String mensajeCancelacion(List<Inscripcion> promovidos, String base) {
		if (promovidos.isEmpty()) {
			return base;
		}
		String nombres = promovidos.stream().map(p -> p.getEstudiante().getNombreCompleto())
				.collect(Collectors.joining(", "));
		return base + " Pasó de la lista de espera a inscrito: " + nombres + ".";
	}

	private String volver(Integer eventoId) {
		return "redirect:/inscripcion/listar" + (eventoId != null ? "?eventoId=" + eventoId : "");
	}

	private void cargarFormulario(Model model, Integer eventoId, Integer estudianteId) {
		model.addAttribute("eventos", eventoService.listar());
		model.addAttribute("estudiantes", usuarioService.listarParticipantesExternos());
		model.addAttribute("eventoId", eventoId);
		model.addAttribute("estudianteId", estudianteId);
	}
}