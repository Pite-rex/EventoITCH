package reyes.itch.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reyes.itch.model.Agenda;
import reyes.itch.model.Espacio;
import reyes.itch.model.Evento;
import reyes.itch.service.AgendaService;
import reyes.itch.service.EspacioService;
import reyes.itch.service.EventoService;

@Controller
@RequestMapping("/agenda")
public class AgendaController {

    private final AgendaService service;
    private final EventoService eventoService;
    private final EspacioService espacioService;

    public AgendaController(AgendaService service,
                            EventoService eventoService,
                            EspacioService espacioService) {
        this.service = service;
        this.eventoService = eventoService;
        this.espacioService = espacioService;
    }

    @GetMapping("/listar")
    public String listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime hora,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime horaDesde,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime horaHasta,
            @RequestParam(required = false) String evento,
            @RequestParam(required = false) String espacio,
            Model model) {
        model.addAttribute("agendas",
                service.buscar(fecha, desde, hasta, hora, horaDesde, horaHasta, evento, espacio));
        return "agenda/listar";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        Agenda agenda = new Agenda();
        agenda.setEvento(new Evento());
        agenda.setEspacio(new Espacio());
        cargarFormulario(model, agenda);
        return "agenda/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Agenda agenda, Model model) {
        String error = service.guardar(agenda);
        if (error != null) {
            model.addAttribute("error", error);
            cargarFormulario(model, agenda);
            return "agenda/formulario";
        }
        return "redirect:/agenda/listar";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Agenda agenda = service.buscarPorId(id).orElse(null);
        if (agenda == null) {
            return "redirect:/agenda/listar";
        }
        cargarFormulario(model, agenda);
        return "agenda/formulario";
    }

    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        Agenda agenda = service.buscarPorId(id).orElse(null);
        if (agenda == null) {
            return "redirect:/agenda/listar";
        }
        model.addAttribute("agenda", agenda);
        return "agenda/detalle";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return "redirect:/agenda/listar";
    }

    private void cargarFormulario(Model model, Agenda agenda) {
        model.addAttribute("agenda", agenda);
        model.addAttribute("eventos", eventoService.listar());
        model.addAttribute("espacios", espacioService.listar());
        model.addAttribute("minFecha", service.fechaMinima(agenda));
        model.addAttribute("excepciones", service.fechasExcepcionales());
    }
}