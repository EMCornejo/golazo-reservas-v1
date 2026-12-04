package pe.golazo.reservas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.entity.HistorialEstado;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;
import pe.golazo.reservas.repository.HistorialEstadoRepository;
import pe.golazo.reservas.security.SecurityUtils;

/** Registra quien y cuando cambia el estado de reservas y pagos (RNF-06). */
@Service
public class HistorialService {
    private final HistorialEstadoRepository repo;
    public HistorialService(HistorialEstadoRepository repo) { this.repo = repo; }

    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(String entidad, Long id, Enum<?> anterior, Enum<?> nuevo, String detalle) {
        repo.save(HistorialEstado.builder().entidad(entidad).entidadId(id)
                .estadoAnterior(anterior == null ? null : anterior.name()).estadoNuevo(nuevo.name())
                .usuario(SecurityUtils.correoActualOSistema()).detalle(detalle)
                .fecha(RelojNegocio.getInstance().ahora()).build());
    }
}
