package reyes.itch.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import reyes.itch.model.Asistencia;
import reyes.itch.model.CodigoQr;
import reyes.itch.model.Inscripcion;
import reyes.itch.repository.CodigoQrRepository;

@Service
public class CodigoQrService {

	private final CodigoQrRepository repo;
	private final InscripcionService inscripcionService;
	private final AgendaService agendaService;
	private final AsistenciaService asistenciaService;

	public CodigoQrService(CodigoQrRepository repo, InscripcionService inscripcionService, AgendaService agendaService,
			AsistenciaService asistenciaService) {
		this.repo = repo;
		this.inscripcionService = inscripcionService;
		this.agendaService = agendaService;
		this.asistenciaService = asistenciaService;
	}

	/** Devuelve el QR de la inscripción; si no existe, lo genera. */
	@Transactional
	public CodigoQr obtenerOCrear(Integer inscripcionId) {
		Inscripcion ins = inscripcionService.buscarPorId(inscripcionId)
				.orElseThrow(() -> error("La inscripción no existe."));
		if (!"INSCRITO".equals(ins.getEstado())) {
			throw error("Solo las inscripciones con estado INSCRITO tienen código QR.");
		}

		List<LocalDate> dias = agendaService.diasDelEvento(ins.getEvento().getId());
		if (dias.isEmpty()) {
			throw error("El evento aún no tiene agenda. Regístrala para poder generar el QR.");
		}
		// Vence al terminar el último día del evento
		LocalDateTime expira = dias.get(dias.size() - 1).atTime(23, 59, 59);

		CodigoQr qr = repo.findByInscripcionId(inscripcionId).orElse(null);
		if (qr == null) {
			String hash = generarHash(inscripcionId);
			qr = new CodigoQr();
			qr.setInscripcion(ins);
			qr.setCodigoHash(hash);
			qr.setQrImagenBase64Url(generarImagen(hash));
			qr.setFechaGeneracion(LocalDateTime.now());
			qr.setFueUsado(false);
		}
		qr.setFechaExpiracion(expira); // se actualiza si la agenda cambió
		qr.setEstatus(1);
		return repo.save(qr);
	}

	/** Valida el código y registra la asistencia de hoy con método QR. */
	@Transactional
	public Asistencia validar(String codigo) {
		if (codigo == null || codigo.isBlank()) {
			throw error("Escanea el QR o escribe el código.");
		}

		CodigoQr qr = repo.findByCodigoHash(codigo.trim()).filter(q -> Integer.valueOf(1).equals(q.getEstatus()))
				.orElseThrow(() -> error("Código QR no válido."));

		if (qr.getFueUsado()) {
			throw error("Código ya utilizado");
		}

		if (qr.getFechaExpiracion() != null && LocalDateTime.now().isAfter(qr.getFechaExpiracion())) {
			throw error("El código QR ya venció.");
		}

		// Reutiliza las reglas de Asistencia: inscrito, día del evento, sin duplicar
		Asistencia asistencia = asistenciaService.registrar(qr.getInscripcion().getId(), LocalDate.now(), "QR");

		qr.setFueUsado(true);
		repo.save(qr);
		return asistencia;
	}

	// Código cifrado: SHA-256 de datos aleatorios
	private String generarHash(Integer inscripcionId) {
		try {
			String base = inscripcionId + ":" + UUID.randomUUID() + ":" + System.nanoTime();
			byte[] digest = MessageDigest.getInstance("SHA-256").digest(base.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("No se pudo generar el código.", e);
		}
	}

	// Imagen PNG en base64, lista para usarse en un <img src="...">
	private String generarImagen(String contenido) {
		try {
			BitMatrix matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, 300, 300);
			ByteArrayOutputStream salida = new ByteArrayOutputStream();
			MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
			return "data:image/png;base64," + Base64.getEncoder().encodeToString(salida.toByteArray());
		} catch (WriterException | IOException e) {
			throw new IllegalStateException("No se pudo generar la imagen del QR.", e);
		}
	}

	private static IllegalArgumentException error(String mensaje) {
		return new IllegalArgumentException(mensaje);
	}
}