package reyes.itch.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import reyes.itch.model.Espacio;
import reyes.itch.service.EspacioService;

@Controller
@RequestMapping("/espacio")
public class EspacioController {

	private final EspacioService service;

	public EspacioController(EspacioService service) {
		this.service = service;
	}

	@GetMapping("/listar")
	public String listar(@RequestParam(required = false) String nombre, Model model) {
		List<Espacio> lista;
		if (nombre != null && !nombre.isBlank()) {
			lista = service.buscarPorNombre(nombre);
		} else {
			lista = service.listar();
		}
		model.addAttribute("espacios", lista);
		return "espacio/listar";
	}

	@GetMapping("/crear")
	public String crear(Model model) {
		model.addAttribute("espacio", new Espacio());
		return "espacio/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute Espacio espacio,
			@RequestParam(value = "foto", required = false) MultipartFile foto,
			@RequestParam(defaultValue = "false") boolean quitarFoto, Model model) {
		try {
			service.guardar(espacio, foto, quitarFoto);
		} catch (IOException | IllegalArgumentException ex) {
			model.addAttribute("error", ex.getMessage());
			return "espacio/formulario";
		}
		return "redirect:/espacio/listar";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model) {
		model.addAttribute("espacio", service.buscarPorId(id).orElse(new Espacio()));
		return "espacio/formulario";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id) {
		service.eliminar(id);
		return "redirect:/espacio/listar";
	}
}