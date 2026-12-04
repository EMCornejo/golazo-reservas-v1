package pe.golazo.reservas.service;

import org.springframework.stereotype.Component;
import pe.golazo.reservas.dto.AuthDtos.UsuarioResponse;
import pe.golazo.reservas.dto.CanchaDtos.CanchaResponse;
import pe.golazo.reservas.dto.PagoDtos.PagoResponse;
import pe.golazo.reservas.dto.ReservaDtos.*;
import pe.golazo.reservas.entity.*;
import pe.golazo.reservas.enums.EstadoPago;
import pe.golazo.reservas.enums.EstadoReserva;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;
import pe.golazo.reservas.repository.HistorialEstadoRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class Mapper {
    private final HistorialEstadoRepository historialRepo;
    private final ParametroService parametros;

    public Mapper(HistorialEstadoRepository historialRepo, ParametroService parametros) {
        this.historialRepo = historialRepo; this.parametros = parametros;
    }

    public UsuarioResponse usuario(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombres(), u.getApellidos(), u.getDni(), u.getCelular(), u.getCorreo(),
                u.getRol().name(), u.getFechaRegistro() == null ? null : u.getFechaRegistro().toString());
    }

    public CanchaResponse cancha(Cancha c) {
        return new CanchaResponse(c.getId(), c.getNombre(), c.getTipo(), c.getCapacidad(), c.getTarifaHora(),
                c.getHoraApertura(), c.getHoraCierre(), c.getEstado(), c.getDescripcion());
    }

    public ReservaResponse reserva(Reserva r, boolean detalle) {
        BigDecimal validado = r.getPagos().stream().filter(p -> p.getEstado() == EstadoPago.VALIDADO)
                .map(Pago::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<PagoResumen> pagos = detalle ? r.getPagos().stream().map(p -> new PagoResumen(p.getId(), p.getMonto(),
                p.getMedio().name(), p.getNumeroOperacion(), p.getFechaPago(), p.getEstado().name(), p.getMotivoRechazo())).toList() : List.of();
        List<HistorialResponse> hist = detalle ? historialRepo.findByEntidadAndEntidadIdOrderByFechaAsc("RESERVA", r.getId()).stream()
                .map(h -> new HistorialResponse(h.getEstadoAnterior(), h.getEstadoNuevo(), h.getUsuario(), h.getDetalle(), h.getFecha().toString())).toList() : List.of();
        String cliente = r.getUsuario() != null ? r.getUsuario().getNombreCompleto() : r.getClientePresencial();
        return new ReservaResponse(r.getId(), r.getCodigo(), r.getCancha().getId(), r.getCancha().getNombre(), r.getCancha().getTipo().name(),
                r.getFecha(), r.getHoraInicio(), r.getHoraFin(), r.getJugadores(), r.getNombreEquipo(), r.getObservaciones(),
                r.getTotal(), r.getAdelanto(), r.getSaldo(), validado, r.getEstado().name(), r.getEstadoPago().name(),
                r.getOrigen().name(), cliente, r.getUsuario() != null ? r.getUsuario().getCorreo() : null,
                r.getExpiraEn() == null ? null : r.getExpiraEn().toString(), r.getFechaCreacion().toString(),
                esCancelablePorCliente(r), pagos, hist);
    }

    public boolean esCancelablePorCliente(Reserva r) {
        if (!List.of(EstadoReserva.PENDIENTE_PAGO, EstadoReserva.PAGO_EN_REVISION, EstadoReserva.CONFIRMADA).contains(r.getEstado())) return false;
        LocalDateTime inicio = LocalDateTime.of(r.getFecha(), r.getHoraInicio());
        return RelojNegocio.getInstance().ahora().plusHours(parametros.cancelacionHoras()).isBefore(inicio)
                || RelojNegocio.getInstance().ahora().plusHours(parametros.cancelacionHoras()).isEqual(inicio);
    }

    public PagoResponse pago(Pago p) {
        Reserva r = p.getReserva();
        String cliente = r.getUsuario() != null ? r.getUsuario().getNombreCompleto() : r.getClientePresencial();
        return new PagoResponse(p.getId(), r.getId(), r.getCodigo(), cliente, r.getCancha().getNombre(), r.getFecha(),
                r.getHoraInicio() + " - " + r.getHoraFin(), r.getTotal(), p.getMonto(), p.getMedio().name(), p.getNumeroOperacion(),
                p.getFechaPago(), p.getEstado().name(), p.getMotivoRechazo(), p.getValidadoPor(),
                p.getFechaValidacion() == null ? null : p.getFechaValidacion().toString(), p.getFechaRegistro().toString());
    }

    public BloqueoResponse bloqueo(Bloqueo b) {
        return new BloqueoResponse(b.getId(), b.getCancha().getId(), b.getCancha().getNombre(), b.getFecha(),
                b.getHoraInicio(), b.getHoraFin(), b.getMotivo(), b.getCreadoPor());
    }
}
