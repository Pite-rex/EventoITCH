package reyes.itch.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class Sesion {

    private Sesion() {
    }

    public static UsuarioDetalle detalle() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioDetalle d) {
            return d;
        }
        return null;
    }

    public static String rol() {
        UsuarioDetalle d = detalle();
        return d == null ? null : d.getRol();
    }

    public static boolean tieneRol(String... roles) {
        String actual = rol();
        if (actual == null) {
            return false;
        }
        for (String r : roles) {
            if (r.equals(actual)) {
                return true;
            }
        }
        return false;
    }

    /** Organizador o administrador: quienes gestionan el sistema. */
    public static boolean esStaff() {
        return tieneRol("ORGANIZADOR", "ADMINISTRADOR");
    }
}