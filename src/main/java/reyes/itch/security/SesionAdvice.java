package reyes.itch.security;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class SesionAdvice {

	@ModelAttribute("usuarioActual")
	public String usuarioActual() {
		UsuarioDetalle d = Sesion.detalle();
		return d == null ? null : d.getNombreCompleto();
	}

	@ModelAttribute("rolActual")
	public String rolActual() {
		return Sesion.rol();
	}

	@ModelAttribute("autenticado")
	public boolean autenticado() {
		return Sesion.detalle() != null;
	}

	@ModelAttribute("esStaff")
	public boolean esStaff() {
		return Sesion.esStaff();
	}

	@ModelAttribute("esAdmin")
	public boolean esAdmin() {
		return Sesion.tieneRol("ADMINISTRADOR");
	}

	@ModelAttribute("esDocente")
	public boolean esDocente() {
		return Sesion.tieneRol("DOCENTE");
	}

	@ModelAttribute("esEstudiante")
	public boolean esEstudiante() {
		return Sesion.tieneRol("ESTUDIANTE");
	}
}