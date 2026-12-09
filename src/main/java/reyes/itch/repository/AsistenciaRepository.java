package reyes.itch.repository;

import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import reyes.itch.model.Asistencia;


public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

    List<Asistencia> findByEventoIdAndEstatus(Integer eventoId, Integer estatus);

    Optional<Asistencia> findByIdAndEstatus(Integer id, Integer estatus);

    Optional<Asistencia> findByInscripcionIdAndFecha(Integer inscripcionId, LocalDate fecha);
    long countByFechaAndEstatus(LocalDate fecha, Integer estatus);
    long countByInscripcionIdAndEstatus(Integer inscripcionId, Integer estatus);
    
    @Query("""
    	    SELECT a.evento.id, a.evento.titulo, COUNT(a)
    	    FROM Asistencia a
    	    WHERE a.estatus = 1
    	      AND (:desde IS NULL OR a.fecha >= :desde)
    	      AND (:hasta IS NULL OR a.fecha <= :hasta)
    	      AND (:eventoId IS NULL OR a.evento.id = :eventoId)
    	    GROUP BY a.evento.id, a.evento.titulo
    	    ORDER BY a.evento.titulo
    	    """)
    	List<Object[]> resumenPorEvento(@Param("desde") LocalDate desde,
    	                                @Param("hasta") LocalDate hasta,
    	                                @Param("eventoId") Integer eventoId);

    	@Query("""
    	    SELECT a.estudiante.id, a.estudiante.nombre, a.estudiante.apellidos,
    	           a.estudiante.numeroControl, COUNT(a)
    	    FROM Asistencia a
    	    WHERE a.estatus = 1 AND a.evento.id = :eventoId
    	      AND (:desde IS NULL OR a.fecha >= :desde)
    	      AND (:hasta IS NULL OR a.fecha <= :hasta)
    	    GROUP BY a.estudiante.id, a.estudiante.nombre, a.estudiante.apellidos, a.estudiante.numeroControl
    	    ORDER BY a.estudiante.nombre
    	    """)
    	List<Object[]> detallePorEvento(@Param("eventoId") Integer eventoId,
    	                                @Param("desde") LocalDate desde,
    	                                @Param("hasta") LocalDate hasta);
}