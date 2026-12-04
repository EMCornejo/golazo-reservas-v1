package pe.golazo.reservas.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Acceso a datos con EntityManager (@Repository) para consultas de reportes.
 * Todas las consultas JPQL usan parametros nombrados, nunca concatenacion de texto.
 */
@Repository
public class ReporteRepository {

    @PersistenceContext
    private EntityManager em;

    /** [nombreCancha, cantidadReservas, horasReservadas, total] */
    public List<Object[]> ocupacionPorCancha(LocalDate desde, LocalDate hasta) {
        return em.createQuery(
                "SELECT c.nombre, COUNT(r), r.cancha.id FROM Reserva r JOIN r.cancha c " +
                "WHERE r.fecha BETWEEN :desde AND :hasta AND r.estado IN (pe.golazo.reservas.enums.EstadoReserva.CONFIRMADA, " +
                "pe.golazo.reservas.enums.EstadoReserva.COMPLETADA, pe.golazo.reservas.enums.EstadoReserva.PAGO_EN_REVISION) " +
                "GROUP BY c.nombre, r.cancha.id ORDER BY c.nombre", Object[].class)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getResultList();
    }

    /** Usa la Named Query Reserva.ingresosPorCancha. */
    public List<Object[]> ingresosPorCancha(LocalDate desde, LocalDate hasta) {
        return em.createNamedQuery("Reserva.ingresosPorCancha", Object[].class)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getResultList();
    }

    public List<Object[]> ingresosPorMedio(LocalDateTime desde, LocalDateTime hasta) {
        return em.createQuery(
                "SELECT p.medio, COUNT(p), SUM(p.monto) FROM Pago p WHERE p.estado = pe.golazo.reservas.enums.EstadoPago.VALIDADO " +
                "AND p.fechaValidacion BETWEEN :desde AND :hasta GROUP BY p.medio ORDER BY p.medio", Object[].class)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getResultList();
    }

    public List<Object[]> reservasConHoras(LocalDate desde, LocalDate hasta) {
        return em.createQuery(
                "SELECT r.cancha.id, r.horaInicio, r.horaFin FROM Reserva r WHERE r.fecha BETWEEN :desde AND :hasta " +
                "AND r.estado IN (pe.golazo.reservas.enums.EstadoReserva.CONFIRMADA, pe.golazo.reservas.enums.EstadoReserva.COMPLETADA, " +
                "pe.golazo.reservas.enums.EstadoReserva.PAGO_EN_REVISION)", Object[].class)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getResultList();
    }
}
