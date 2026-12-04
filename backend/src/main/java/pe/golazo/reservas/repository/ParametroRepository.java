package pe.golazo.reservas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.golazo.reservas.entity.Parametro;

public interface ParametroRepository extends JpaRepository<Parametro, String> {}
