package pe.golazo.reservas.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.golazo.reservas.entity.Reserva;
import pe.golazo.reservas.enums.EstadoReserva;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @Query(name = "Reserva.contarSolapadas")
    long contarSolapadas(@Param("canchaId") Long canchaId, @Param("fecha") LocalDate fecha,
                         @Param("inicio") LocalTime inicio, @Param("fin") LocalTime fin,
                         @Param("estados") Collection<EstadoReserva> estados, @Param("excluirId") Long excluirId);

    @Query("SELECT r FROM Reserva r JOIN FETCH r.cancha LEFT JOIN FETCH r.usuario WHERE r.fecha = :fecha AND r.estado IN :estados")
    List<Reserva> findActivasPorFecha(@Param("fecha") LocalDate fecha, @Param("estados") Collection<EstadoReserva> estados);

    @Query(value = "SELECT r FROM Reserva r JOIN FETCH r.cancha WHERE r.usuario.id = :usuarioId",
           countQuery = "SELECT COUNT(r) FROM Reserva r WHERE r.usuario.id = :usuarioId")
    Page<Reserva> findByUsuario(@Param("usuarioId") Long usuarioId, Pageable pageable);

    @Query(value = "SELECT r FROM Reserva r JOIN FETCH r.cancha LEFT JOIN FETCH r.usuario WHERE " +
            "(:estado IS NULL OR r.estado = :estado) AND (:fecha IS NULL OR r.fecha = :fecha) AND (:canchaId IS NULL OR r.cancha.id = :canchaId)",
           countQuery = "SELECT COUNT(r) FROM Reserva r WHERE (:estado IS NULL OR r.estado = :estado) AND " +
            "(:fecha IS NULL OR r.fecha = :fecha) AND (:canchaId IS NULL OR r.cancha.id = :canchaId)")
    Page<Reserva> filtrar(@Param("estado") EstadoReserva estado, @Param("fecha") LocalDate fecha,
                          @Param("canchaId") Long canchaId, Pageable pageable);

    @Query("SELECT r FROM Reserva r WHERE r.estado = pe.golazo.reservas.enums.EstadoReserva.PENDIENTE_PAGO AND r.expiraEn < :ahora")
    List<Reserva> findPendientesVencidas(@Param("ahora") LocalDateTime ahora);

    @Query("SELECT r FROM Reserva r WHERE r.estado = pe.golazo.reservas.enums.EstadoReserva.CONFIRMADA AND " +
           "(r.fecha < :hoy OR (r.fecha = :hoy AND r.horaFin <= :hora))")
    List<Reserva> findConfirmadasFinalizadas(@Param("hoy") LocalDate hoy, @Param("hora") LocalTime hora);

    long countByCanchaIdAndFechaGreaterThanEqualAndEstadoIn(Long canchaId, LocalDate fecha, Collection<EstadoReserva> estados);
    boolean existsByCodigo(String codigo);
    long countByFechaAndEstadoIn(LocalDate fecha, Collection<EstadoReserva> estados);
}
