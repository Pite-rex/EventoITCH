package reyes.itch.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import reyes.itch.model.Espacio;
import reyes.itch.model.Evento;
import reyes.itch.repository.EventoRepository;

@Service
public class EventoService {

    private final EventoRepository repo;
    private final EspacioService espacioService;
    private final NotificacionService notificacionService;

    public EventoService(EventoRepository repo, EspacioService espacioService,
                         NotificacionService notificacionService) {
        this.repo = repo;
        this.espacioService = espacioService;
        this.notificacionService = notificacionService;
    }

    public List<Evento> listar() {
        return repo.findByEstatus(1);
    }

    public List<Evento> buscarPorTitulo(String titulo) {
        return repo.findByTituloContainingIgnoreCaseAndEstatus(titulo, 1);
    }

    public List<Evento> buscarPorLugar(String lugar) {
        return repo.findByEspacioNombreContainingIgnoreCaseAndEstatus(lugar, 1);
    }

    public Optional<Evento> buscarPorId(Integer id) {
        return repo.findByIdAndEstatus(id, 1);
    }

    /** Devuelve null si se guardó bien, o el mensaje de error. */
    public String guardar(Evento e) {
        Espacio espacio = espacioService.buscarPorId(e.getEspacio().getId()).orElse(null);
        if (espacio == null) {
            return "El espacio seleccionado no existe.";
        }
        if (e.getCupoMaximo() != null && espacio.getCapacidad() != null
                && e.getCupoMaximo() > espacio.getCapacidad()) {
            return "El cupo máximo (" + e.getCupoMaximo() + ") excede la capacidad del espacio \""
                    + espacio.getNombre() + "\" (" + espacio.getCapacidad() + ").";
        }

        // Estado que tenía antes (se lee antes de guardar para detectar el cambio)
        String estadoAnterior = null;
        if (e.getId() != null) {
            estadoAnterior = repo.findById(e.getId()).map(Evento::getEstado).orElse(null);
        }

        // Si es nuevo y ya existe uno con ese título, se reactiva en lugar de duplicar
        if (e.getId() == null) {
            Optional<Evento> existente = repo.findByTituloIgnoreCase(e.getTitulo());
            if (existente.isPresent()) {
                Evento x = existente.get();
                x.setDescripcion(e.getDescripcion());
                x.setCategoria(e.getCategoria());
                x.setEspacio(e.getEspacio());
                x.setOrganizador(e.getOrganizador());
                x.setCupoMaximo(e.getCupoMaximo());
                x.setEsAlAireLibre(e.getEsAlAireLibre());
                x.setEstado(e.getEstado());
                x.setEstatus(1);
                repo.save(x);
                return null;
            }
        }

        e.setEstatus(1);
        Evento guardado = repo.save(e);
        avisarCambioDeEstado(guardado, estadoAnterior);
        return null;
    }

    public void eliminar(Integer id) {
        repo.findById(id).ifPresent(e -> {
            e.setEstatus(0); // borrado lógico
            repo.save(e);
        });
    }

    /** Si el evento se cancela, reprograma o cambia de ubicación, avisa a sus inscritos. */
    private void avisarCambioDeEstado(Evento evento, String estadoAnterior) {
        String nuevo = evento.getEstado();
        if (nuevo == null || nuevo.equals(estadoAnterior)) {
            return;
        }

        String titulo;
        String mensaje;
        if ("CANCELADO".equals(nuevo)) {
            titulo = "Evento cancelado";
            mensaje = "El evento \"" + evento.getTitulo() + "\" fue cancelado.";
        } else if ("REPROGRAMADO".equals(nuevo)) {
            titulo = "Evento reprogramado";
            mensaje = "El evento \"" + evento.getTitulo() + "\" fue reprogramado. "
                    + "Consulta la nueva fecha en la agenda.";
        } else if ("CAMBIO_UBICACION".equals(nuevo)) {
            titulo = "Cambio de ubicación";
            mensaje = "El evento \"" + evento.getTitulo() + "\" cambió de ubicación. "
                    + "Consulta los detalles en la agenda.";
        } else {
            return;
        }
        notificacionService.notificarInscritosDelEvento(evento, titulo, mensaje);
    }
}