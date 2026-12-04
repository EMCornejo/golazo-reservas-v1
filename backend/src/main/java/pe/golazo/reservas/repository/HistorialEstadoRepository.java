package pe.golazo.reservas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.golazo.reservas.entity.HistorialEstado;

import java.util.List;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {
    List<HistorialEstado> findByEntidadAndEntidadIdOrderByFechaAsc(String entidad, Long entidadId);
}
