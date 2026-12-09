package reyes.itch.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import reyes.itch.dto.RegistroInvitado;
import reyes.itch.service.AutenticacionService;

@Controller
public class RegistroController {

	private final AutenticacionService service;

	public RegistroController(AutenticacionService service) {
		this.service = service;
	}

	@GetMapping("/registro")
	public String formulario(Model model) {
		model.addAttribute("registro", new RegistroInvitado());
		return "registro";
	}

	@PostMapping("/registro")
	public String registrar(@ModelAttribute("registro") RegistroInvitado registro, Model model) {
		String error = service.registrarInvitado(registro);
		if (error != null) {
			registro.setPassword(null);
			registro.setConfirmar(null);
			model.addAttribute("error", error);
			return "registro";
		}
		return "redirect:/login?solicitud";
	}
}