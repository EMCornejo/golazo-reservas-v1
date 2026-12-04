package pe.golazo.reservas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.dto.CanchaDtos.*;
import pe.golazo.reservas.entity.Cancha;
import pe.golazo.reservas.enums.EstadoCancha;
import pe.golazo.reservas.enums.EstadoReserva;
import pe.golazo.reservas.enums.TipoCancha;
import pe.golazo.reservas.exception.BusinessException;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;
import pe.golazo.reservas.repository.CanchaRepository;
import pe.golazo.reservas.repository.ReservaRepository;

import java.util.List;

@Service
public class CanchaService {
    static final List<EstadoReserva> ACTIVAS = List.of(EstadoReserva.PENDIENTE_PAGO, EstadoReserva.PAGO_EN_REVISION, EstadoReserva.CONFIRMADA);

    private final CanchaRepository repo;
    private final ReservaRepository reservas;
    private final Mapper mapper;

    public CanchaService(CanchaRepository repo, ReservaRepository reservas, Mapper mapper) {
        this.repo = repo; this.reservas = reservas; this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CanchaResponse> listarActivas(TipoCancha tipo) {
        List<Cancha> l = tipo == null ? repo.findByEstadoOrderByNombre(EstadoCancha.ACTIVA)
                : repo.findByTipoAndEstadoOrderByNombre(tipo, EstadoCancha.ACTIVA);
        return l.stream().map(mapper::cancha).toList();
    }

    @Transactional(readOnly = true)
    public List<CanchaResponse> listarTodas() { return repo.findAllByOrderByNombre().stream().map(mapper::cancha).toList(); }

    @Transactional(readOnly = true)
    public CanchaResponse obtener(Long id) { return mapper.cancha(buscar(id)); }

    @Transactional(rollbackFor = Exception.class)
    public CanchaResponse crear(CanchaRequest r) {
        validar(r);
        if (repo.existsByNombreIgnoreCase(r.nombre().trim())) throw BusinessException.conflict("Ya existe una cancha con ese nombre");
        Cancha c = new Cancha();
        copiar(r, c);
        return mapper.cancha(repo.save(c));
    }

    @Transactional(rollbackFor = Exception.class)
    public CanchaResponse actualizar(Long id, CanchaRequest r) {
        validar(r);
        Cancha c = buscar(id);
        if (repo.existsByNombreIgnoreCaseAndIdNot(r.nombre().trim(), id)) throw BusinessException.conflict("Ya existe una cancha con ese nombre");
        if (r.estado() != EstadoCancha.ACTIVA && c.getEstado() == EstadoCancha.ACTIVA) verificarSinReservasFuturas(id, "cambiar su estado");
        copiar(r, c);
        return mapper.cancha(c);
    }

    @Transactional(rollbackFor = Exception.class)
    public CanchaResponse cambiarEstado(Long id, EstadoCancha estado) {
        Cancha c = buscar(id);
        if (estado != EstadoCancha.ACTIVA) verificarSinReservasFuturas(id, "desactivarla o ponerla en mantenimiento");
        c.setEstado(estado);
        return mapper.cancha(c);
    }

    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id) {
        Cancha c = buscar(id);
        verificarSinReservasFuturas(id, "eliminarla");
        try {
            repo.delete(c);
            repo.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw BusinessException.conflict("La cancha tiene historial de reservas; desactivela en lugar de eliminarla");
        }
    }

    private void verificarSinReservasFuturas(Long id, String accion) {
        long n = reservas.countByCanchaIdAndFechaGreaterThanEqualAndEstadoIn(id, RelojNegocio.getInstance().hoy(), ACTIVAS);
        if (n > 0) throw BusinessException.conflict("La cancha tiene " + n + " reserva(s) futura(s). Reprogramelas o cancelelas antes de " + accion);
    }

    private void validar(CanchaRequest r) {
        if (!r.horaCierre().isAfter(r.horaApertura())) throw new BusinessException("La hora de cierre debe ser posterior a la de apertura");
        if (r.horaApertura().getMinute() != 0 || r.horaCierre().getMinute() != 0) throw new BusinessException("Los horarios deben ser en horas exactas");
    }

    private void copiar(CanchaRequest r, Cancha c) {
        c.setNombre(r.nombre().trim()); c.setTipo(r.tipo()); c.setCapacidad(r.capacidad()); c.setTarifaHora(r.tarifaHora());
        c.setHoraApertura(r.horaApertura()); c.setHoraCierre(r.horaCierre()); c.setEstado(r.estado());
        c.setDescripcion(r.descripcion() == null ? null : r.descripcion().trim());
    }

    Cancha buscar(Long id) { return repo.findById(id).orElseThrow(() -> BusinessException.notFound("Cancha no encontrada")); }
}
