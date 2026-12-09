package reyes.itch.security;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import reyes.itch.model.Autenticacion;

public class UsuarioDetalle implements UserDetails {

	private static final long serialVersionUID = 1L;

	private final Integer autenticacionId;
	private final Integer usuarioId;
	private final String username;
	private final String passwordHash;
	private final String nombreCompleto;
	private final String rol;
	private final boolean activo;

	public UsuarioDetalle(Autenticacion a) {
		this.autenticacionId = a.getId();
		this.usuarioId = a.getUsuario().getId();
		this.username = a.getUsername();
		this.passwordHash = a.getPasswordHash();
		this.nombreCompleto = a.getUsuario().getNombreCompleto();
		this.rol = a.getRol().getNombre();
		this.activo = Integer.valueOf(1).equals(a.getEstatus())
				&& Integer.valueOf(1).equals(a.getUsuario().getEstatus())
				&& (a.getEstadoSolicitud() == null || "APROBADA".equals(a.getEstadoSolicitud()));
	}

	public Integer getAutenticacionId() {
		return autenticacionId;
	}

	public Integer getUsuarioId() {
		return usuarioId;
	}

	public String getNombreCompleto() {
		return nombreCompleto;
	}

	public String getRol() {
		return rol;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
	}

	@Override
	public String getPassword() {
		return passwordHash;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isEnabled() {
		return activo;
	}
}