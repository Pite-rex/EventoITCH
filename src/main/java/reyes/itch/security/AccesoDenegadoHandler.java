package reyes.itch.security;

import java.io.IOException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AccesoDenegadoHandler implements AccessDeniedHandler {

	@Override
	public void handle(HttpServletRequest req, HttpServletResponse res, AccessDeniedException ex) throws IOException {
		String ruta = req.getRequestURI().substring(req.getContextPath().length());
		String modulo = AccesoPorModulo.desdeRuta(ruta).map(AccesoPorModulo.Modulo::nombre).orElse("");
		res.sendRedirect(req.getContextPath() + "/acceso-denegado?modulo="
				+ java.net.URLEncoder.encode(modulo, java.nio.charset.StandardCharsets.UTF_8));
	}
}