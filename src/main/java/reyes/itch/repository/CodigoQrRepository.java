package reyes.itch.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.CodigoQr;

public interface CodigoQrRepository extends JpaRepository<CodigoQr, Integer> {

	Optional<CodigoQr> findByInscripcionId(Integer inscripcionId);

	Optional<CodigoQr> findByCodigoHash(String codigoHash);
}