package pe.golazo.reservas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.dto.ReservaDtos.*;
import pe.golazo.reservas.entity.Bloqueo;
import pe.golazo.reservas.entity.Cancha;
import pe.golazo.reservas.exception.BusinessException;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;
import pe.golazo.reservas.repository.BloqueoRepository;
import pe.golazo.reservas.repository.CanchaRepository;
import pe.golazo.reservas.repository.ReservaRepository;
import pe.golazo.reservas.security.SecurityUtils;

import java.util.List;

/** RF-12: bloqueo de horarios por mantenimiento o eventos. */
@Service
public class BloqueoService {
    private final BloqueoRepository repo;
    private final CanchaRepository canchas;
    private final ReservaRepository reservas;
    private final Mapper mapper;

    public BloqueoService(BloqueoRepository repo, CanchaRepository canchas, ReservaRepository reservas, Mapper mapper) {
        this.repo = repo; this.canchas = canchas; this.reservas = reservas; this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<BloqueoResponse> listar() {
        return repo.findDesde(RelojNegocio.getInstance().hoy()).stream().map(mapper::bloqueo).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public BloqueoResponse crear(BloqueoRequest r) {
        if (!r.horaFin().isAfter(r.horaInicio())) throw new BusinessException("La hora fin debe ser posterior a la hora inicio");
        if (r.fecha().isBefore(RelojNegocio.getInstance().hoy())) throw new BusinessException("No se puede bloquear una fecha pasada");
        Cancha c = canchas.bloquearPorId(r.canchaId()).orElseThrow(() -> BusinessException.notFound("Cancha no encontrada"));
        if (reservas.contarSolapadas(c.getId(), r.fecha(), r.horaInicio(), r.horaFin(), CanchaService.ACTIVAS, null) > 0) {
            throw BusinessException.conflict("Existen reservas activas en ese horario. Reprogramelas antes de bloquear");
        }
        if (repo.contarSolapados(c.getId(), r.fecha(), r.horaInicio(), r.horaFin()) > 0) {
            throw BusinessException.conflict("Ya existe un bloqueo en ese horario");
        }
        Bloqueo b = repo.save(Bloqueo.builder().cancha(c).fecha(r.fecha()).horaInicio(r.horaInicio()).horaFin(r.horaFin())
                .motivo(r.motivo().trim()).creadoPor(SecurityUtils.correoActualOSistema()).build());
        return mapper.bloqueo(b);
    }

    @Transactional(rollbackFor = Exception.class)
    public void eliminar(Long id) {
        if (!repo.existsById(id)) throw BusinessException.notFound("Bloqueo no encontrado");
        repo.deleteById(id);
    }
}
