package reyes.itch.service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reyes.itch.model.Clima;
import reyes.itch.model.Evento;
import reyes.itch.repository.ClimaRepository;

@Service
public class ClimaService {

	@Value("${app.clima.ciudad}")
	private String ciudad;

	@Value("${app.clima.latitud}")
	private double latitud;

	@Value("${app.clima.longitud}")
	private double longitud;

	@Value("${app.clima.umbral-lluvia-riesgo:60}")
	private int umbralRiesgo;

	private final ClimaRepository repo;
	private final WeatherService weatherService;
	private final EventoService eventoService;
	private final AgendaService agendaService;

	public ClimaService(ClimaRepository repo, WeatherService weatherService, EventoService eventoService,
			AgendaService agendaService) {
		this.repo = repo;
		this.weatherService = weatherService;
		this.eventoService = eventoService;
		this.agendaService = agendaService;
	}

	public int getUmbralRiesgo() {
		return umbralRiesgo;
	}

	public Optional<Clima> ultimoDelEvento(Integer eventoId) {
		return repo.findFirstByEventoIdAndEstatusOrderByFechaConsultaDesc(eventoId, 1);
	}

	/** Consulta el pronóstico de los días del evento y guarda el resultado. */
	@Transactional
	public Clima consultar(Integer eventoId) throws IOException, InterruptedException {
		Evento evento = eventoService.buscarPorId(eventoId)
				.orElseThrow(() -> new IllegalArgumentException("El evento no existe."));
		if (!Boolean.TRUE.equals(evento.getEsAlAireLibre())) {
			throw new IllegalArgumentException("El clima solo se consulta para eventos al aire libre.");
		}

		List<LocalDate> dias = agendaService.diasDelEvento(eventoId);
		if (dias.isEmpty()) {
			throw new IllegalArgumentException("El evento aún no tiene agenda. Regístrala primero.");
		}
		LocalDate hoy = LocalDate.now();
		LocalDate desde = dias.stream().filter(d -> !d.isBefore(hoy)).min(LocalDate::compareTo).orElse(dias.get(0));
		LocalDate hasta = dias.stream().max(LocalDate::compareTo).orElseThrow();

		WeatherService.PronosticoRango p = weatherService.pronosticoRango(desde, hasta);

		Clima c = new Clima();
		c.setEvento(evento);
		c.setCiudad(ciudad);
		c.setLatitud(latitud);
		c.setLongitud(longitud);
		c.setTemperatura(p.temperaturaMaxima);
		c.setProbabilidadLluvia(p.probabilidadLluviaMaxima);
		c.setCondicionClimatica(p.condicion);
		c.setVelocidadViento(p.velocidadVientoMaxima);
		c.setFechaConsulta(LocalDateTime.now());
		c.setAlertaRiesgo(p.probabilidadLluviaMaxima >= umbralRiesgo);
		c.setEstatus(1);
		return repo.save(c);
	}
}