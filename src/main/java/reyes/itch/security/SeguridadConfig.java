package reyes.itch.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SeguridadConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filtros(HttpSecurity http, AccesoDenegadoHandler denegado) throws Exception {

		http.authorizeHttpRequests(auth -> auth
				// Públicas: cartelera de eventos, login, registro, aviso de acceso denegado y
				// archivos estáticos
				.requestMatchers("/", "/login", "/registro", "/acceso-denegado", "/assets/**", "/imagenes/**", "/error")
				.permitAll()
				// Solo el administrador
				.requestMatchers("/diaexcepcional/**", "/usuario/**", "/solicitudes/**").hasRole("ADMINISTRADOR")
				// Docente: solo consultar la asistencia (las acciones siguen siendo del staff)
				.requestMatchers("/asistencia/listar").hasAnyRole("ORGANIZADOR", "ADMINISTRADOR", "DOCENTE")
				// Gestión: organizador y administrador
				.requestMatchers("/panel", "/evento/**", "/categoria/**", "/espacio/**", "/agenda/**",
						"/inscripcion/**", "/asistencia/**", "/qr/**", "/notificacion/**", "/reporte/**", "/clima/**")
				.hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")
				// Mi cuenta: cualquiera con sesión (estudiante, invitado, docente, staff)
				.requestMatchers("/mis/**").authenticated()
				// Todo lo demás (por ejemplo /inicio) solo pide haber iniciado sesión
				.anyRequest().authenticated())
				.formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/inicio", false).permitAll()
						.failureHandler((req, res, ex) -> {
							String destino = (ex instanceof org.springframework.security.authentication.DisabledException)
									? "/login?pendiente"
									: "/login?error";
							res.sendRedirect(req.getContextPath() + destino);
						}))
				.logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
				.exceptionHandling(e -> e.accessDeniedHandler(denegado))
				.headers(h -> h.frameOptions(f -> f.sameOrigin()));

		return http.build();
	}
}