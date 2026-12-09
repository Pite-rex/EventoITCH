package reyes.itch.controller;

import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import reyes.itch.service.AgendaService;
import reyes.itch.service.AsistenciaService;
import reyes.itch.service.CategoriaService;
import reyes.itch.service.EspacioService;
import reyes.itch.service.EventoService;
import reyes.itch.service.InscripcionService;

@Controller
public class PanelController {

	private final EventoService eventoService;
	private final CategoriaService categoriaService;
	private final EspacioService espacioService;
	private final AgendaService agendaService;
	private final InscripcionService inscripcionService;
	private final AsistenciaService asistenciaService;

	public PanelController(EventoService eventoService, CategoriaService categoriaService,
			EspacioService espacioService, AgendaService agendaService, InscripcionService inscripcionService,
			AsistenciaService asistenciaService) {
		this.eventoService = eventoService;
		this.categoriaService = categoriaService;
		this.espacioService = espacioService;
		this.agendaService = agendaService;
		this.inscripcionService = inscripcionService;
		this.asistenciaService = asistenciaService;
	}

	@GetMapping("/panel")
	public String panel(Model model) {
		model.addAttribute("totalEventos", eventoService.listar().size());
		model.addAttribute("totalCategorias", categoriaService.listar().size());
		model.addAttribute("totalEspacios", espacioService.listar().size());
		model.addAttribute("totalAgenda", agendaService.listar().size());
		model.addAttribute("totalInscritos", inscripcionService.contarPorEstado("INSCRITO"));
		model.addAttribute("totalEspera", inscripcionService.contarPorEstado("EN_LISTA_ESPERA"));
		model.addAttribute("asistenciasHoy", asistenciaService.contarDelDia(LocalDate.now()));
		return "panel";
	}
}
