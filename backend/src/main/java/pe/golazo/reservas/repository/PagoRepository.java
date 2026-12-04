package pe.golazo.reservas.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.golazo.reservas.entity.Pago;
import pe.golazo.reservas.enums.EstadoPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    @Query(value = "SELECT p FROM Pago p JOIN FETCH p.reserva r JOIN FETCH r.cancha LEFT JOIN FETCH r.usuario WHERE (:estado IS NULL OR p.estado = :estado)",
           countQuery = "SELECT COUNT(p) FROM Pago p WHERE (:estado IS NULL OR p.estado = :estado)")
    Page<Pago> filtrar(@Param("estado") EstadoPago estado, Pageable pageable);

    long countByEstado(EstadoPago estado);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.reserva.id = :reservaId AND p.estado = pe.golazo.reservas.enums.EstadoPago.VALIDADO")
    BigDecimal totalValidado(@Param("reservaId") Long reservaId);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.reserva.id = :reservaId AND p.estado <> pe.golazo.reservas.enums.EstadoPago.RECHAZADO")
    BigDecimal totalInformadoNoRechazado(@Param("reservaId") Long reservaId);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.estado = pe.golazo.reservas.enums.EstadoPago.VALIDADO " +
           "AND p.fechaValidacion BETWEEN :desde AND :hasta")
    BigDecimal ingresosValidadosEntre(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
