package pe.golazo.reservas.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.dto.PagoDtos.*;
import pe.golazo.reservas.entity.Pago;
import pe.golazo.reservas.entity.Reserva;
import pe.golazo.reservas.enums.*;
import pe.golazo.reservas.exception.BusinessException;
import pe.golazo.reservas.pattern.factory.ValidadorPagoFactory;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;
import pe.golazo.reservas.repository.PagoRepository;
import pe.golazo.reservas.repository.ReservaRepository;
import pe.golazo.reservas.security.SecurityUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PagoService {
    private final PagoRepository pagos;
    private final ReservaRepository reservas;
    private final ReservaService reservaService;
    private final ValidadorPagoFactory factory;
    private final HistorialService historial;
    private final ParametroService parametros;
    private final Mapper mapper;

    public PagoService(PagoRepository pagos, ReservaRepository reservas, ReservaService reservaService, ValidadorPagoFactory factory,
                       HistorialService historial, ParametroService parametros, Mapper mapper) {
        this.pagos = pagos; this.reservas = reservas; this.reservaService = reservaService; this.factory = factory;
        this.historial = historial; this.parametros = parametros; this.mapper = mapper;
    }

    /** RF-13: el cliente informa un pago (queda En revision). */
    @Transactional(rollbackFor = Exception.class)
    public PagoResponse registrar(Long reservaId, PagoRequest req) {
        Reserva r = reservaService.buscar(reservaId);
        reservaService.verificarPropietario(r);
        if (!CanchaService.ACTIVAS.contains(r.getEstado())) throw new BusinessException("La reserva no admite pagos en su estado actual");
        if (req.fechaPago().isAfter(RelojNegocio.getInstance().hoy())) throw new BusinessException("La fecha de pago no puede ser posterior a hoy");
        factory.crear(req.medio()).validar(req);
        BigDecimal pendiente = r.getTotal().subtract(pagos.totalInformadoNoRechazado(r.getId()));
        if (req.monto().compareTo(pendiente) > 0) {
            throw new BusinessException("El monto no puede superar el saldo pendiente de S/ " + pendiente.max(BigDecimal.ZERO));
        }
        Pago p = Pago.builder().reserva(r).monto(req.monto()).medio(req.medio())
                .numeroOperacion(req.numeroOperacion() == null || req.numeroOperacion().isBlank() ? null : req.numeroOperacion().trim())
                .fechaPago(req.fechaPago()).estado(EstadoPago.EN_REVISION).fechaRegistro(RelojNegocio.getInstance().ahora()).build();
        pagos.save(p);
        r.getPagos().add(p);
        historial.registrar("PAGO", p.getId(), null, EstadoPago.EN_REVISION, "Pago informado de S/ " + p.getMonto() + " por " + p.getMedio());
        if (r.getEstado() == EstadoReserva.PENDIENTE_PAGO) {
            r.setEstado(EstadoReserva.PAGO_EN_REVISION);
            r.setExpiraEn(null);
            historial.registrar("RESERVA", r.getId(), EstadoReserva.PENDIENTE_PAGO, EstadoReserva.PAGO_EN_REVISION, "Pago informado por el cliente");
        }
        return mapper.pago(p);
    }

    @Transactional(readOnly = true)
    public Page<PagoResponse> filtrar(EstadoPago estado, Pageable pageable) { return pagos.filtrar(estado, pageable).map(mapper::pago); }

    /** RF-14: validar pago y actualizar estado de pago y de la reserva. */
    @Transactional(rollbackFor = Exception.class)
    public PagoResponse validar(Long id) {
        Pago p = buscarEnRevision(id);
        p.setEstado(EstadoPago.VALIDADO);
        p.setValidadoPor(SecurityUtils.correoActualOSistema());
        p.setFechaValidacion(RelojNegocio.getInstance().ahora());
        historial.registrar("PAGO", p.getId(), EstadoPago.EN_REVISION, EstadoPago.VALIDADO, "Pago validado");
        pagos.flush();
        recalcular(p.getReserva());
        return mapper.pago(p);
    }

    /** RF-14: el rechazo exige un motivo; la reserva vuelve a Pendiente de pago con nuevo tiempo de retencion. */
    @Transactional(rollbackFor = Exception.class)
    public PagoResponse rechazar(Long id, String motivo) {
        Pago p = buscarEnRevision(id);
        p.setEstado(EstadoPago.RECHAZADO);
        p.setMotivoRechazo(motivo.trim());
        p.setValidadoPor(SecurityUtils.correoActualOSistema());
        p.setFechaValidacion(RelojNegocio.getInstance().ahora());
        historial.registrar("PAGO", p.getId(), EstadoPago.EN_REVISION, EstadoPago.RECHAZADO, "Rechazado: " + motivo.trim());
        pagos.flush();
        recalcular(p.getReserva());
        return mapper.pago(p);
    }

    private void recalcular(Reserva r) {
        BigDecimal validado = pagos.totalValidado(r.getId());
        r.setSaldo(r.getTotal().subtract(validado).max(BigDecimal.ZERO));
        r.setEstadoPago(validado.compareTo(r.getTotal()) >= 0 ? EstadoPagoReserva.PAGADO
                : validado.compareTo(r.getAdelanto()) >= 0 && validado.signum() > 0 ? EstadoPagoReserva.ADELANTO : EstadoPagoReserva.PENDIENTE);
        boolean hayEnRevision = r.getPagos().stream().anyMatch(x -> x.getEstado() == EstadoPago.EN_REVISION);
        EstadoReserva ant = r.getEstado();
        if (r.getEstadoPago() != EstadoPagoReserva.PENDIENTE && List.of(EstadoReserva.PENDIENTE_PAGO, EstadoReserva.PAGO_EN_REVISION).contains(ant)) {
            r.setEstado(EstadoReserva.CONFIRMADA);
            r.setExpiraEn(null);
            historial.registrar("RESERVA", r.getId(), ant, EstadoReserva.CONFIRMADA, "Confirmada al validar el pago");
        } else if (r.getEstadoPago() == EstadoPagoReserva.PENDIENTE && ant == EstadoReserva.PAGO_EN_REVISION && !hayEnRevision) {
            r.setEstado(EstadoReserva.PENDIENTE_PAGO);
            r.setExpiraEn(RelojNegocio.getInstance().ahora().plusMinutes(parametros.retencionMin()));
            historial.registrar("RESERVA", r.getId(), ant, EstadoReserva.PENDIENTE_PAGO, "Pago insuficiente o rechazado; vuelve a Pendiente de pago");
        }
    }

    private Pago buscarEnRevision(Long id) {
        Pago p = pagos.findById(id).orElseThrow(() -> BusinessException.notFound("Pago no encontrado"));
        if (p.getEstado() != EstadoPago.EN_REVISION) throw BusinessException.conflict("El pago ya fue " + p.getEstado().name().toLowerCase());
        return p;
    }
}
