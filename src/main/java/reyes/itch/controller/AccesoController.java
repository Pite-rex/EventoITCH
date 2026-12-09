package reyes.itch.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reyes.itch.security.AccesoPorModulo;

@Controller
public class AccesoController {

	@GetMapping("/acceso-denegado")
	public String denegado(@RequestParam(required = false) String modulo, Model model) {
		model.addAttribute("modulo", modulo == null || modulo.isBlank() ? "Este módulo" : modulo);
		AccesoPorModulo.MODULOS_POR_NOMBRE.values().stream().filter(m -> m.nombre().equals(modulo)).findFirst()
				.ifPresent(m -> model.addAttribute("roles", String.join(", ", m.roles())));
		return "error/403";
	}
}