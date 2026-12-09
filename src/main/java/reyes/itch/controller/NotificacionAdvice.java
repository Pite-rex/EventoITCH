package reyes.itch.controller;

import java.util.List;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import reyes.itch.model.Notificacion;
import reyes.itch.security.Sesion;
import reyes.itch.security.UsuarioDetalle;
import reyes.itch.service.NotificacionService;

@ControllerAdvice(assignableTypes = { InicioController.class, PanelController.class, EventoController.class,
		CategoriaController.class, EspacioController.class, AgendaController.class, InscripcionController.class,
		AsistenciaController.class, CodigoQrController.class, NotificacionController.class,
		DiaExcepcionalController.class, MiCuentaController.class, ReporteController.class, ClimaController.class,
		UsuarioController.class })
public class NotificacionAdvice {

	private final NotificacionService service;

	public NotificacionAdvice(NotificacionService service) {
		this.service = service;
	}

	@ModelAttribute("notifNoLeidas")
	public long noLeidas() {
		if (Sesion.esStaff()) {
			return service.contarNoLeidas();
		}
		UsuarioDetalle d = Sesion.detalle();
		if (d == null) {
			return 0;
		}
		return service.buscar(d.getUsuarioId(), null).stream().filter(n -> !Boolean.TRUE.equals(n.getLeido())).count();
	}

	@ModelAttribute("notifRecientes")
	public List<Notificacion> recientes() {
		if (Sesion.esStaff()) {
			return service.recientesNoLeidas();
		}
		UsuarioDetalle d = Sesion.detalle();
		if (d == null) {
			return List.of();
		}
		return service.buscar(d.getUsuarioId(), null).stream().filter(n -> !Boolean.TRUE.equals(n.getLeido())).limit(5)
				.toList();
	}
}