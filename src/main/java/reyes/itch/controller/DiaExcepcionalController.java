package reyes.itch.controller;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reyes.itch.service.DiaExcepcionalService;

@Controller
@RequestMapping("/diaexcepcional")
public class DiaExcepcionalController {

	private final DiaExcepcionalService service;

	public DiaExcepcionalController(DiaExcepcionalService service) {
		this.service = service;
	}

	@GetMapping("/listar")
	public String listar(Model model) {
		model.addAttribute("dias", service.listar());
		model.addAttribute("hoy", LocalDate.now());
		return "diaexcepcional/listar";
	}

	@PostMapping("/guardar")
	public String guardar(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@RequestParam(required = false) String motivo, RedirectAttributes ra) {
		String error = service.guardar(fecha, motivo);
		if (error != null) {
			ra.addFlashAttribute("error", error);
		} else {
			ra.addFlashAttribute("mensaje", "Día activado: " + fecha + ".");
		}
		return "redirect:/diaexcepcional/listar";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
		String error = service.eliminar(id);
		if (error != null) {
			ra.addFlashAttribute("error", error);
		} else {
			ra.addFlashAttribute("mensaje", "Día desactivado.");
		}
		return "redirect:/diaexcepcional/listar";
	}
}