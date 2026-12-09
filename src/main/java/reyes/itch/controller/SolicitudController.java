package reyes.itch.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reyes.itch.model.Autenticacion;
import reyes.itch.service.AutenticacionService;

@Controller
@RequestMapping("/solicitudes")
public class SolicitudController {

	private final AutenticacionService service;

	public SolicitudController(AutenticacionService service) {
		this.service = service;
	}

	@GetMapping
	public String listar(Model model) {
		List<Autenticacion> pendientes = service.pendientes();
		model.addAttribute("pendientes", pendientes);
		return "solicitud/listar";
	}

	@PostMapping("/{id}/aprobar")
	public String aprobar(@PathVariable Integer id, RedirectAttributes ra) {
		service.resolverSolicitud(id, true);
		ra.addFlashAttribute("mensaje", "Solicitud aprobada.");
		return "redirect:/solicitudes";
	}

	@PostMapping("/{id}/rechazar")
	public String rechazar(@PathVariable Integer id, RedirectAttributes ra) {
		service.resolverSolicitud(id, false);
		ra.addFlashAttribute("mensaje", "Solicitud rechazada.");
		return "redirect:/solicitudes";
	}
}