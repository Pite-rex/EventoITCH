package reyes.itch.controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reyes.itch.model.Asistencia;
import reyes.itch.security.Sesion;
import reyes.itch.service.AgendaService;
import reyes.itch.service.AsistenciaService;
import reyes.itch.service.EventoService;

@Controller
@RequestMapping("/asistencia")
public class AsistenciaController {

	private final AsistenciaService service;
	private final EventoService eventoService;
	private final AgendaService agendaService;

	public AsistenciaController(AsistenciaService service, EventoService eventoService, AgendaService agendaService) {
		this.service = service;
		this.eventoService = eventoService;
		this.agendaService = agendaService;
	}

	@GetMapping("/listar")
	public String listar(@RequestParam(required = false) Integer eventoId, Model model) {
		boolean esAdmin = Sesion.tieneRol("ADMINISTRADOR");
		boolean puedeEditar = Sesion.esStaff(); // el docente solo consulta

		model.addAttribute("eventos", eventoService.listar());
		model.addAttribute("eventoId", eventoId);
		model.addAttribute("modoAdmin", esAdmin);

		if (eventoId != null) {
			eventoService.buscarPorId(eventoId).ifPresent(e -> {
				List<LocalDate> dias = agendaService.diasDelEvento(eventoId);
				model.addAttribute("eventoSel", e);
				model.addAttribute("dias", dias);
				model.addAttribute("filas", service.matriz(eventoId, dias, esAdmin, puedeEditar));
				model.addAttribute("ventanaHoy", service.ventanaDeHoy(eventoId));
			});
		}
		return "asistencia/listar";
	}

	@GetMapping("/registrar")
	public String registrar(@RequestParam Integer inscripcionId, @RequestParam Integer eventoId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, RedirectAttributes ra) {
		try {
			Asistencia a = service.registrar(inscripcionId, fecha, "MANUAL", Sesion.tieneRol("ADMINISTRADOR"));
			ra.addFlashAttribute("mensaje",
					"Asistencia registrada: " + a.getEstudiante().getNombreCompleto() + " (" + fecha + ").");
		} catch (IllegalArgumentException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/asistencia/listar?eventoId=" + eventoId;
	}

	@GetMapping("/quitar/{id}")
	public String quitar(@PathVariable Integer id, @RequestParam Integer eventoId, RedirectAttributes ra) {
		try {
			service.quitar(id, Sesion.tieneRol("ADMINISTRADOR"));
			ra.addFlashAttribute("mensaje", "Asistencia eliminada.");
		} catch (IllegalArgumentException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/asistencia/listar?eventoId=" + eventoId;
	}
}