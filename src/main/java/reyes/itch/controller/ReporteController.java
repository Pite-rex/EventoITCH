package reyes.itch.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.lowagie.text.DocumentException;
import reyes.itch.service.EventoService;
import reyes.itch.service.ReportePdfService;
import reyes.itch.service.ReporteService;

@Controller
@RequestMapping("/reporte")
public class ReporteController {

	private final ReporteService service;
	private final ReportePdfService pdfService;
	private final EventoService eventoService;

	public ReporteController(ReporteService service, ReportePdfService pdfService, EventoService eventoService) {
		this.service = service;
		this.pdfService = pdfService;
		this.eventoService = eventoService;
	}

	@GetMapping
	public String formulario(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dia,
			@RequestParam(required = false) Integer eventoId, Model model) {

		model.addAttribute("eventos", eventoService.listar());
		model.addAttribute("desde", desde);
		model.addAttribute("hasta", hasta);
		model.addAttribute("dia", dia);
		model.addAttribute("eventoId", eventoId);
		model.addAttribute("hayBusqueda", false);
		model.addAttribute("resumen", java.util.List.of());
		model.addAttribute("total", 0L);

		// Un día específico equivale a desde = hasta = dia
		LocalDate d1 = (dia != null) ? dia : desde;
		LocalDate d2 = (dia != null) ? dia : hasta;

		if (d1 != null || d2 != null || eventoId != null) {
			var resumen = service.resumenPorEvento(d1, d2, eventoId);
			model.addAttribute("resumen", resumen);
			model.addAttribute("total", service.total(resumen));
			model.addAttribute("hayBusqueda", true);

			if (eventoId != null) {
				var detalle = service.detallePorEvento(eventoId, d1, d2);
				model.addAttribute("detalle", detalle);
				eventoService.buscarPorId(eventoId).ifPresent(e -> model.addAttribute("eventoNombre", e.getTitulo()));
			}
		}
		return "reporte/listar";
	}

	@GetMapping("/pdf")
	public ResponseEntity<Resource> pdf(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dia,
			@RequestParam(required = false) Integer eventoId, @RequestParam(defaultValue = "false") boolean descargar)
			throws DocumentException, IOException {

		LocalDate d1 = (dia != null) ? dia : desde;
		LocalDate d2 = (dia != null) ? dia : hasta;

		List<ReporteService.ResumenEvento> resumen = service.resumenPorEvento(d1, d2, eventoId);
		long total = service.total(resumen);

		List<ReporteService.DetalleEstudiante> detalle = null;
		String nombreEvento = null;
		if (eventoId != null) {
			detalle = service.detallePorEvento(eventoId, d1, d2);
			nombreEvento = eventoService.buscarPorId(eventoId).map(e -> e.getTitulo()).orElse(null);
		}

		byte[] datos = pdfService.generar(d1, d2, nombreEvento, resumen, detalle, total);
		String disposicion = (descargar ? "attachment" : "inline") + "; filename=reporte_asistencia.pdf";

		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION, disposicion).body(new ByteArrayResource(datos));
	}
}