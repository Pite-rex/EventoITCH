package reyes.itch.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reyes.itch.model.Categoria;
import reyes.itch.model.Espacio;
import reyes.itch.model.Evento;
import reyes.itch.service.CategoriaService;
import reyes.itch.service.EspacioService;
import reyes.itch.service.EventoService;

@Controller
@RequestMapping("/evento")
public class EventoController {

    private final EventoService service;
    private final CategoriaService categoriaService;
    private final EspacioService espacioService;

    public EventoController(EventoService service,
                            CategoriaService categoriaService,
                            EspacioService espacioService) {
        this.service = service;
        this.categoriaService = categoriaService;
        this.espacioService = espacioService;
    }

    @GetMapping("/listarevento")
    public String listar(@RequestParam(required = false) Integer id,
                         @RequestParam(required = false) String nombre,
                         @RequestParam(required = false) String lugar,
                         Model model) {
        List<Evento> lista;
        if (id != null) {
            lista = service.buscarPorId(id).map(List::of).orElse(List.of());
        } else if (nombre != null && !nombre.isBlank()) {
            lista = service.buscarPorTitulo(nombre);
        } else if (lugar != null && !lugar.isBlank()) {
            lista = service.buscarPorLugar(lugar);
        } else {
            lista = service.listar();
        }
        model.addAttribute("eventos", lista);
        return "evento/listarevento";
    }

    @GetMapping("/creareventos")
    public String crear(Model model) {
        Evento evento = new Evento();
        evento.setCategoria(new Categoria()); // evita null en los select
        evento.setEspacio(new Espacio());
        cargarFormulario(model, evento);
        return "evento/creareventos";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Evento evento, Model model) {
        String error = service.guardar(evento);
        if (error != null) {
            model.addAttribute("error", error);
            cargarFormulario(model, evento);
            return "evento/creareventos";
        }
        return "redirect:/evento/listarevento";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Evento evento = service.buscarPorId(id).orElse(null);
        if (evento == null) {
            return "redirect:/evento/listarevento";
        }
        cargarFormulario(model, evento);
        return "evento/creareventos";
    }

    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        Evento evento = service.buscarPorId(id).orElse(null);
        if (evento == null) {
            return "redirect:/evento/listarevento";
        }
        model.addAttribute("evento", evento);
        return "evento/detalle";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return "redirect:/evento/listarevento";
    }

    private void cargarFormulario(Model model, Evento evento) {
        model.addAttribute("evento", evento);
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("espacios", espacioService.listar());
    }
}