package reyes.itch.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class WeatherService {

	/** Clima de este momento, para el widget público. */
	public static class ClimaActual {
		public double temperatura;
		public double velocidadViento;
		public String condicion;
	}

	/** Pronóstico máximo (lluvia y viento) dentro de un rango de días. */
	public static class PronosticoRango {
		public double temperaturaMaxima;
		public int probabilidadLluviaMaxima;
		public double velocidadVientoMaxima;
		public String condicion;
	}

	@Value("${app.clima.latitud}")
	private double latitud;

	@Value("${app.clima.longitud}")
	private double longitud;

	private final HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
	private final ObjectMapper mapper = new ObjectMapper();

	public ClimaActual actual() {
		String url = "https://api.open-meteo.com/v1/forecast?latitude=" + latitud + "&longitude=" + longitud
				+ "&current_weather=true&timezone=America/Mexico_City";
		try {
			JsonNode raiz = consultar(url);
			JsonNode actual = raiz.path("current_weather");

			ClimaActual c = new ClimaActual();
			c.temperatura = actual.path("temperature").asDouble();
			c.velocidadViento = actual.path("windspeed").asDouble();
			c.condicion = describirCodigo(actual.path("weathercode").asInt());
			return c;
		} catch (Exception ex) {
			// Respaldo si Open-Meteo responde 503 o no hay red durante la demo
			ClimaActual respaldo = new ClimaActual();
			respaldo.temperatura = 24.0;
			respaldo.velocidadViento = 11.0;
			respaldo.condicion = "Parcialmente nublado (estimado)";
			return respaldo;
		}
	}

	/**
	 * Pronóstico diario entre dos fechas (Open-Meteo solo cubre unos 16 días hacia
	 * adelante).
	 */
	public PronosticoRango pronosticoRango(LocalDate desde, LocalDate hasta) throws IOException, InterruptedException {
		String url = "https://api.open-meteo.com/v1/forecast?latitude=" + latitud + "&longitude=" + longitud
				+ "&daily=temperature_2m_max,precipitation_probability_max,windspeed_10m_max,weathercode"
				+ "&timezone=America/Mexico_City&start_date=" + desde + "&end_date=" + hasta;
		JsonNode raiz = consultar(url);
		JsonNode diario = raiz.path("daily");

		List<Double> temps = aListaDouble(diario.path("temperature_2m_max"));
		List<Double> lluvias = aListaDouble(diario.path("precipitation_probability_max"));
		List<Double> vientos = aListaDouble(diario.path("windspeed_10m_max"));
		List<Double> codigos = aListaDouble(diario.path("weathercode"));

		if (temps.isEmpty()) {
			throw new IOException("Open-Meteo no devolvió pronóstico para ese rango de fechas "
					+ "(suele cubrir hasta unos 16 días hacia adelante).");
		}

		PronosticoRango p = new PronosticoRango();
		p.temperaturaMaxima = Collections_max(temps);
		p.probabilidadLluviaMaxima = (int) Math.round(Collections_max(lluvias));
		p.velocidadVientoMaxima = Collections_max(vientos);
		p.condicion = describirCodigo((int) Math.round(Collections_max(codigos)));
		return p;
	}

	private JsonNode consultar(String url) throws IOException, InterruptedException {
		HttpRequest peticion = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "EventoITCH-App/1.0")
				.timeout(Duration.ofSeconds(8)).GET().build();
		HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
		if (respuesta.statusCode() != 200) {
			throw new IOException("Open-Meteo respondió con el código " + respuesta.statusCode());
		}
		return mapper.readTree(respuesta.body());
	}

	private static List<Double> aListaDouble(JsonNode arreglo) {
		return arreglo.isMissingNode() ? List.of()
				: java.util.stream.StreamSupport.stream(arreglo.spliterator(), false).map(JsonNode::asDouble).toList();
	}

	private static double Collections_max(List<Double> lista) {
		return lista.stream().mapToDouble(Double::doubleValue).max().orElse(0);
	}

	// Códigos WMO que usa Open-Meteo, resumidos a un texto legible
	private static String describirCodigo(int codigo) {
		if (codigo == 0)
			return "Despejado";
		if (codigo <= 3)
			return "Parcialmente nublado";
		if (codigo == 45 || codigo == 48)
			return "Niebla";
		if (codigo >= 51 && codigo <= 57)
			return "Llovizna";
		if (codigo >= 61 && codigo <= 67)
			return "Lluvia";
		if (codigo >= 71 && codigo <= 77)
			return "Nieve";
		if (codigo >= 80 && codigo <= 82)
			return "Chubascos";
		if (codigo >= 95)
			return "Tormenta eléctrica";
		return "Sin datos";
	}
}