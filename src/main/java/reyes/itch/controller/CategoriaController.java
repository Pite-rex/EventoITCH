package reyes.itch.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reyes.itch.model.Categoria;
import reyes.itch.service.CategoriaService;

@Controller
@RequestMapping("/categoria")
public class CategoriaController {

	private final CategoriaService service;

	public CategoriaController(CategoriaService service) {
		this.service = service;
	}

	@GetMapping("/listar")
	public String listar(@RequestParam(required = false) Integer id, @RequestParam(required = false) String nombre,
			Model model) {
		List<Categoria> lista;
		if (id != null) {
			lista = service.buscarPorId(id).map(List::of).orElse(List.of());
		} else if (nombre != null && !nombre.isBlank()) {
			lista = service.buscarPorNombre(nombre);
		} else {
			lista = service.listar();
		}
		model.addAttribute("categorias", lista);
		return "categoria/listar";
	}

	@GetMapping("/crear")
	public String crear(Model model) {
		model.addAttribute("categoria", new Categoria());
		return "categoria/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute Categoria categoria) {
		service.guardar(categoria);
		return "redirect:/categoria/listar";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model) {
		model.addAttribute("categoria", service.buscarPorId(id).orElse(new Categoria()));
		return "categoria/formulario";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id) {
		service.eliminar(id);
		return "redirect:/categoria/listar";
	}
}