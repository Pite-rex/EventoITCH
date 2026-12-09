package reyes.itch.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import reyes.itch.service.ClimaService;
import reyes.itch.service.EventoService;

@Controller
@RequestMapping("/clima")
public class ClimaController {

	private final ClimaService service;
	private final EventoService eventoService;

	public ClimaController(ClimaService service, EventoService eventoService) {
		this.service = service;
		this.eventoService = eventoService;
	}

	@GetMapping("/evento/{id}")
	public String ver(@PathVariable Integer id, Model model) {
		eventoService.buscarPorId(id).ifPresent(e -> model.addAttribute("evento", e));
		service.ultimoDelEvento(id).ifPresent(c -> model.addAttribute("clima", c));
		model.addAttribute("umbral", service.getUmbralRiesgo());
		return "clima/evento";
	}

	@GetMapping("/evento/{id}/consultar")
	public String consultar(@PathVariable Integer id, Model model) {
		eventoService.buscarPorId(id).ifPresent(e -> model.addAttribute("evento", e));
		try {
			model.addAttribute("clima", service.consultar(id));
		} catch (Exception ex) {
			model.addAttribute("error", ex.getMessage());
			service.ultimoDelEvento(id).ifPresent(c -> model.addAttribute("clima", c));
		}
		model.addAttribute("umbral", service.getUmbralRiesgo());
		return "clima/evento";
	}
}