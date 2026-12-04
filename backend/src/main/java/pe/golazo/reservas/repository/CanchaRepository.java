package pe.golazo.reservas.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.golazo.reservas.entity.Cancha;
import pe.golazo.reservas.enums.EstadoCancha;
import pe.golazo.reservas.enums.TipoCancha;

import java.util.List;
import java.util.Optional;

public interface CanchaRepository extends JpaRepository<Cancha, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
    List<Cancha> findByEstadoOrderByNombre(EstadoCancha estado);
    List<Cancha> findByTipoAndEstadoOrderByNombre(TipoCancha tipo, EstadoCancha estado);
    List<Cancha> findAllByOrderByNombre();

    /** Bloqueo pesimista de la cancha: serializa reservas concurrentes sobre la misma cancha (RNF-05). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Cancha c WHERE c.id = :id")
    Optional<Cancha> bloquearPorId(@Param("id") Long id);
}
