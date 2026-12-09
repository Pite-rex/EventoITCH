package reyes.itch.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reyes.itch.repository.TipoUsuarioRepository;
import reyes.itch.service.AutenticacionService;
import reyes.itch.service.UsuarioService;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

	private final UsuarioService usuarioService;
	private final TipoUsuarioRepository tipoRepo;
	private final AutenticacionService autenticacionService;

	public UsuarioController(UsuarioService usuarioService, TipoUsuarioRepository tipoRepo,
			AutenticacionService autenticacionService) {
		this.usuarioService = usuarioService;
		this.tipoRepo = tipoRepo;
		this.autenticacionService = autenticacionService;
	}

	@GetMapping("/listar")
	public String listar(Model model) {
		model.addAttribute("usuarios", usuarioService.listar());
		model.addAttribute("tipos", tipoRepo.findAll());
		return "usuario/listar";
	}

	@PostMapping("/rol/{id}")
	public String cambiarRol(@PathVariable Integer id, @RequestParam Integer tipoId, RedirectAttributes ra) {
		String error = autenticacionService.cambiarRol(id, tipoId);
		if (error != null) {
			ra.addFlashAttribute("error", error);
		} else {
			ra.addFlashAttribute("mensaje", "Rol actualizado.");
		}
		return "redirect:/usuario/listar";
	}
}