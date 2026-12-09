package reyes.itch.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import reyes.itch.model.Autenticacion;

public interface AutenticacionRepository extends JpaRepository<Autenticacion, Integer> {

	Optional<Autenticacion> findByUsernameIgnoreCase(String username);

	boolean existsByUsernameIgnoreCase(String username);
	List<Autenticacion> findByEstadoSolicitud(String estadoSolicitud);
}