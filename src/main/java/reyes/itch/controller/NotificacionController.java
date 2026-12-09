package reyes.itch.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reyes.itch.service.NotificacionService;
import reyes.itch.service.UsuarioService;

@Controller
@RequestMapping("/notificacion")
public class NotificacionController {

	private final NotificacionService service;
	private final UsuarioService usuarioService;

	public NotificacionController(NotificacionService service, UsuarioService usuarioService) {
		this.service = service;
		this.usuarioService = usuarioService;
	}

	@GetMapping("/listar")
	public String listar(@RequestParam(required = false) Integer usuarioId,
			@RequestParam(required = false) String estado, Model model) {
		model.addAttribute("notificaciones", service.buscar(usuarioId, estado));
		model.addAttribute("estudiantes", usuarioService.listarEstudiantes());
		model.addAttribute("usuarioId", usuarioId);
		model.addAttribute("estadoSel", estado);
		return "notificacion/listar";
	}

	// Desde la campanita: marca como leída y abre la lista
	@GetMapping("/leer/{id}")
	public String leer(@PathVariable Integer id) {
		service.marcarLeida(id);
		return "redirect:/notificacion/listar";
	}

	@GetMapping("/marcar/{id}")
	public String marcar(@PathVariable Integer id) {
		service.marcarLeida(id);
		return "redirect:/notificacion/listar";
	}

	@GetMapping("/marcartodas")
	public String marcarTodas(@RequestParam(required = false) Integer usuarioId, RedirectAttributes ra) {
		int total = service.marcarTodasLeidas(usuarioId);
		ra.addFlashAttribute("mensaje", total + " notificaciones marcadas como leídas.");
		return "redirect:/notificacion/listar";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
		service.eliminar(id);
		ra.addFlashAttribute("mensaje", "Notificación eliminada.");
		return "redirect:/notificacion/listar";
	}
}