package reyes.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "clima")
public class Clima {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "evento_id", nullable = false)
	private Evento evento;

	@Column(length = 80)
	private String ciudad;

	private Double latitud;
	private Double longitud;

	private Double temperatura; // °C, máxima pronosticada en el rango del evento
	private Integer probabilidadLluvia; // % máximo dentro del rango del evento
	@Column(length = 60)
	private String condicionClimatica; // texto legible (Despejado, Lluvia, Tormenta...)
	private Double velocidadViento; // km/h, máxima pronosticada

	private LocalDateTime fechaConsulta;

	private Boolean alertaRiesgo = false;

	private Integer estatus = 1; // 1 = activo, 0 = inactivo

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

	public String getCiudad() {
		return ciudad;
	}

	public void setCiudad(String ciudad) {
		this.ciudad = ciudad;
	}

	public Double getLatitud() {
		return latitud;
	}

	public void setLatitud(Double latitud) {
		this.latitud = latitud;
	}

	public Double getLongitud() {
		return longitud;
	}

	public void setLongitud(Double longitud) {
		this.longitud = longitud;
	}

	public Double getTemperatura() {
		return temperatura;
	}

	public void setTemperatura(Double temperatura) {
		this.temperatura = temperatura;
	}

	public Integer getProbabilidadLluvia() {
		return probabilidadLluvia;
	}

	public void setProbabilidadLluvia(Integer probabilidadLluvia) {
		this.probabilidadLluvia = probabilidadLluvia;
	}

	public String getCondicionClimatica() {
		return condicionClimatica;
	}

	public void setCondicionClimatica(String condicionClimatica) {
		this.condicionClimatica = condicionClimatica;
	}

	public Double getVelocidadViento() {
		return velocidadViento;
	}

	public void setVelocidadViento(Double velocidadViento) {
		this.velocidadViento = velocidadViento;
	}

	public LocalDateTime getFechaConsulta() {
		return fechaConsulta;
	}

	public void setFechaConsulta(LocalDateTime fechaConsulta) {
		this.fechaConsulta = fechaConsulta;
	}

	public Boolean getAlertaRiesgo() {
		return alertaRiesgo;
	}

	public void setAlertaRiesgo(Boolean alertaRiesgo) {
		this.alertaRiesgo = alertaRiesgo;
	}

	public Integer getEstatus() {
		return estatus;
	}

	public void setEstatus(Integer estatus) {
		this.estatus = estatus;
	}
}