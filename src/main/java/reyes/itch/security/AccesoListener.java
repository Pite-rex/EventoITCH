package reyes.itch.security;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import reyes.itch.service.AutenticacionService;

@Component
public class AccesoListener {

    private final AutenticacionService service;

    public AccesoListener(AutenticacionService service) {
        this.service = service;
    }

    @EventListener
    public void alIniciarSesion(AuthenticationSuccessEvent evento) {
        if (evento.getAuthentication().getPrincipal() instanceof UsuarioDetalle d) {
            service.registrarAcceso(d.getAutenticacionId());
        }
    }
}
