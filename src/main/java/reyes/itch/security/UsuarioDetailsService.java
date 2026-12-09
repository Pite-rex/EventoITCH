package reyes.itch.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import reyes.itch.model.Autenticacion;
import reyes.itch.repository.AutenticacionRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

	private final AutenticacionRepository repo;

	public UsuarioDetailsService(AutenticacionRepository repo) {
		this.repo = repo;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Autenticacion a = repo.findByUsernameIgnoreCase(username.trim())
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
		return new UsuarioDetalle(a);
	}
}