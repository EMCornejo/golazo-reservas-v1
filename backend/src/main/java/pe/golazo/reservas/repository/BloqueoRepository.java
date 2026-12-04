package pe.golazo.reservas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.golazo.reservas.entity.Bloqueo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BloqueoRepository extends JpaRepository<Bloqueo, Long> {
    @Query("SELECT b FROM Bloqueo b JOIN FETCH b.cancha WHERE b.fecha = :fecha")
    List<Bloqueo> findByFecha(@Param("fecha") LocalDate fecha);

    @Query("SELECT b FROM Bloqueo b JOIN FETCH b.cancha WHERE b.fecha >= :desde ORDER BY b.fecha, b.horaInicio")
    List<Bloqueo> findDesde(@Param("desde") LocalDate desde);

    @Query("SELECT COUNT(b) FROM Bloqueo b WHERE b.cancha.id = :canchaId AND b.fecha = :fecha AND b.horaInicio < :fin AND b.horaFin > :inicio")
    long contarSolapados(@Param("canchaId") Long canchaId, @Param("fecha") LocalDate fecha,
                         @Param("inicio") LocalTime inicio, @Param("fin") LocalTime fin);
}
