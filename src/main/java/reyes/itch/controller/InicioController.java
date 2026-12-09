package reyes.itch.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import reyes.itch.security.Sesion;
import reyes.itch.service.AgendaService;
import reyes.itch.service.WeatherService;

@Controller
public class InicioController {

	private final AgendaService agendaService;
	private final WeatherService weatherService;

	public InicioController(AgendaService agendaService) {
		this.agendaService = agendaService;
		this.weatherService = new WeatherService();
	}

	// Pública: eventos presentes y futuros, sin búsqueda
	@GetMapping("/")
	public String publico(Model model) {
		model.addAttribute("agendas", agendaService.vigentes());
		model.addAttribute("hoy", LocalDate.now());
		try {
		    model.addAttribute("climaHoy", weatherService.actual());
		} catch (Exception ex) {
			
		    model.addAttribute("climaError", "No se pudo obtener el clima en este momento.");
		}
		return "inicio";
	}

	// Después del login: el staff va a su panel; los demás, a la cartelera
	@GetMapping("/inicio")
	public String segunRol() {
		
		return Sesion.esStaff() ? "redirect:/panel" : "redirect:/";
	}
}