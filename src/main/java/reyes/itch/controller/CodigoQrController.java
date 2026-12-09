package reyes.itch.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reyes.itch.model.Asistencia;
import reyes.itch.model.CodigoQr;
import reyes.itch.service.CodigoQrService;

@Controller
@RequestMapping("/qr")
public class CodigoQrController {

	private final CodigoQrService service;

	public CodigoQrController(CodigoQrService service) {
		this.service = service;
	}

	@GetMapping("/ver/{inscripcionId}")
	public String ver(@PathVariable Integer inscripcionId, Model model) {
		try {
			CodigoQr qr = service.obtenerOCrear(inscripcionId);
			model.addAttribute("qr", qr);
		} catch (IllegalArgumentException ex) {
			model.addAttribute("error", ex.getMessage());
		}
		return "qr/ver";
	}

	@GetMapping("/validar")
	public String validar() {
		return "qr/validar";
	}

	@PostMapping("/validar")
	public String procesar(@RequestParam String codigo, RedirectAttributes ra) {
		try {
			Asistencia a = service.validar(codigo);
			ra.addFlashAttribute("mensaje", "Asistencia registrada: " + a.getEstudiante().getNombreCompleto() + " — "
					+ a.getEvento().getTitulo() + " (" + a.getFecha() + ").");
		} catch (IllegalArgumentException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/qr/validar"; // queda listo para escanear el siguiente
	}
}