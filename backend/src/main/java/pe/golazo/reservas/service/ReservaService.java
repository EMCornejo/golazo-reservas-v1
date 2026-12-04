package pe.golazo.reservas.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.dto.ReservaDtos.*;
import pe.golazo.reservas.entity.Cancha;
import pe.golazo.reservas.entity.Reserva;
import pe.golazo.reservas.entity.Usuario;
import pe.golazo.reservas.enums.*;
import pe.golazo.reservas.exception.BusinessException;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;
import pe.golazo.reservas.repository.*;
import pe.golazo.reservas.security.SecurityUtils;
import pe.golazo.reservas.security.UsuarioPrincipal;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.*;
import java.time.format.DateTimeFormatter;

@Service
public class ReservaService {
    public static final String MSG_OCUPADO = "Este horario acaba de ser reservado por otra persona. Elige otro horario";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ReservaRepository reservas;
    private final CanchaRepository canchas;
    private final BloqueoRepository bloqueos;
    private final UsuarioRepository usuarios;
    private final PagoRepository pagos;
    private final TarifaService tarifas;
    private final ParametroService parametros;
    private final HistorialService historial;
    private final Mapper mapper;

    public ReservaService(ReservaRepository reservas, CanchaRepository canchas, BloqueoRepository bloqueos, UsuarioRepository usuarios,
                          PagoRepository pagos, TarifaService tarifas, ParametroService parametros, HistorialService historial, Mapper mapper) {
        this.reservas = reservas; this.canchas = canchas; this.bloqueos = bloqueos; this.usuarios = usuarios; this.pagos = pagos;
        this.tarifas = tarifas; this.parametros = parametros; this.historial = historial; this.mapper = mapper;
    }

    /** RF-06, RF-07, RF-08: registra la reserva verificando cruces dentro de una transaccion con bloqueo de la cancha. */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public ReservaResponse crear(ReservaRequest r) {
        UsuarioPrincipal p = SecurityUtils.actual();
        Usuario u = usuarios.findById(p.getId()).orElseThrow();
        Cancha c = validarYBloquear(r.canchaId(), r.fecha(), r.horaInicio(), r.horaFin(), r.jugadores(), null, true);
        BigDecimal total = tarifas.total(c, r.horaInicio(), r.horaFin());
        Reserva res = Reserva.builder().codigo(generarCodigo(r.fecha())).usuario(u).cancha(c).fecha(r.fecha())
                .horaInicio(r.horaInicio()).horaFin(r.horaFin()).jugadores(r.jugadores())
                .nombreEquipo(limpiar(r.nombreEquipo())).observaciones(limpiar(r.observaciones()))
                .total(total).adelanto(tarifas.adelanto(total)).saldo(total)
                .estado(EstadoReserva.PENDIENTE_PAGO).estadoPago(EstadoPagoReserva.PENDIENTE).origen(OrigenReserva.WEB)
                .expiraEn(RelojNegocio.getInstance().ahora().plusMinutes(parametros.retencionMin()))
                .fechaCreacion(RelojNegocio.getInstance().ahora()).build();
        reservas.save(res);
        historial.registrar("RESERVA", res.getId(), null, res.getEstado(), "Reserva creada por el cliente");
        return mapper.reserva(res, true);
    }

    /** RF-12: reserva manual para clientes presenciales. */
    @Transactional(rollbackFor = Exception.class)
    public ReservaResponse crearManual(ReservaManualRequest r) {
        Cancha c = validarYBloquear(r.canchaId(), r.fecha(), r.horaInicio(), r.horaFin(), r.jugadores(), null, false);
        BigDecimal total = tarifas.total(c, r.horaInicio(), r.horaFin());
        EstadoReserva estado = r.confirmada() ? EstadoReserva.CONFIRMADA : EstadoReserva.PENDIENTE_PAGO;
        Reserva res = Reserva.builder().codigo(generarCodigo(r.fecha())).clientePresencial(r.clientePresencial().trim()).cancha(c)
                .fecha(r.fecha()).horaInicio(r.horaInicio()).horaFin(r.horaFin()).jugadores(r.jugadores())
                .nombreEquipo(limpiar(r.nombreEquipo())).observaciones(limpiar(r.observaciones()))
                .total(total).adelanto(tarifas.adelanto(total)).saldo(total).estado(estado)
                .estadoPago(EstadoPagoReserva.PENDIENTE).origen(OrigenReserva.MANUAL)
                .expiraEn(r.confirmada() ? null : RelojNegocio.getInstance().ahora().plusMinutes(parametros.retencionMin()))
                .fechaCreacion(RelojNegocio.getInstance().ahora()).build();
        reservas.save(res);
        historial.registrar("RESERVA", res.getId(), null, estado, "Reserva manual registrada por el administrador");
        return mapper.reserva(res, true);
    }

    @Transactional(readOnly = true)
    public Page<ReservaResponse> misReservas(Pageable pageable) {
        return reservas.findByUsuario(SecurityUtils.actual().getId(), pageable).map(r -> mapper.reserva(r, false));
    }

    @Transactional(readOnly = true)
    public ReservaResponse detalle(Long id) {
        Reserva r = buscar(id);
        verificarPropietario(r);
        return mapper.reserva(r, true);
    }

    @Transactional(readOnly = true)
    public Page<ReservaResponse> filtrar(EstadoReserva estado, LocalDate fecha, Long canchaId, Pageable pageable) {
        return reservas.filtrar(estado, fecha, canchaId, pageable).map(r -> mapper.reserva(r, false));
    }

    /** RF-10: cancelacion por el cliente dentro del plazo permitido. */
    @Transactional(rollbackFor = Exception.class)
    public ReservaResponse cancelarCliente(Long id, String motivo) {
        Reserva r = buscar(id);
        verificarPropietario(r);
        if (!mapper.esCancelablePorCliente(r)) {
            throw new BusinessException("Solo puedes cancelar hasta " + parametros.cancelacionHoras() + " horas antes del inicio de una reserva activa");
        }
        cancelar(r, motivo == null || motivo.isBlank() ? "Cancelada por el cliente" : "Cancelada por el cliente: " + motivo.trim());
        return mapper.reserva(r, true);
    }

    /** RF-10: el administrador puede cancelar cualquier reserva activa. */
    @Transactional(rollbackFor = Exception.class)
    public ReservaResponse cancelarAdmin(Long id, String motivo) {
        Reserva r = buscar(id);
        if (!CanchaService.ACTIVAS.contains(r.getEstado())) throw new BusinessException("La reserva no esta activa");
        cancelar(r, motivo == null || motivo.isBlank() ? "Cancelada por el administrador" : "Cancelada por el administrador: " + motivo.trim());
        return mapper.reserva(r, true);
    }

    /** RF-10 / HU-12: reprogramar una reserva verificando nuevamente cruces. */
    @Transactional(rollbackFor = Exception.class)
    public ReservaResponse modificar(Long id, ModificarReservaRequest m) {
        Reserva r = buscar(id);
        if (!CanchaService.ACTIVAS.contains(r.getEstado())) throw new BusinessException("Solo se pueden modificar reservas activas");
        Cancha c = validarYBloquear(m.canchaId(), m.fecha(), m.horaInicio(), m.horaFin(), m.jugadores(), r.getId(), false);
        BigDecimal total = tarifas.total(c, m.horaInicio(), m.horaFin());
        BigDecimal validado = pagos.totalValidado(r.getId());
        r.setCancha(c); r.setFecha(m.fecha()); r.setHoraInicio(m.horaInicio()); r.setHoraFin(m.horaFin());
        r.setJugadores(m.jugadores()); r.setObservaciones(limpiar(m.observaciones()));
        r.setTotal(total); r.setAdelanto(tarifas.adelanto(total)); r.setSaldo(total.subtract(validado).max(BigDecimal.ZERO));
        historial.registrar("RESERVA", r.getId(), r.getEstado(), r.getEstado(),
                "Reprogramada a " + c.getNombre() + " " + m.fecha() + " " + m.horaInicio() + "-" + m.horaFin());
        return mapper.reserva(r, true);
    }

    @Transactional(rollbackFor = Exception.class)
    public ReservaResponse completar(Long id) {
        Reserva r = buscar(id);
        if (r.getEstado() != EstadoReserva.CONFIRMADA) throw new BusinessException("Solo se completan reservas confirmadas");
        EstadoReserva ant = r.getEstado();
        r.setEstado(EstadoReserva.COMPLETADA);
        historial.registrar("RESERVA", r.getId(), ant, r.getEstado(), "Marcada como completada");
        return mapper.reserva(r, true);
    }

    /** RF-09: libera horarios de reservas sin pago informado dentro del tiempo de retencion. */
    @Transactional(rollbackFor = Exception.class)
    public int cancelarVencidas() {
        var vencidas = reservas.findPendientesVencidas(RelojNegocio.getInstance().ahora());
        vencidas.forEach(r -> cancelar(r, "Cancelada automaticamente: no se informo el pago dentro del tiempo de retencion"));
        return vencidas.size();
    }

    @Transactional(rollbackFor = Exception.class)
    public int completarFinalizadas() {
        var l = reservas.findConfirmadasFinalizadas(RelojNegocio.getInstance().hoy(), RelojNegocio.getInstance().horaActual());
        l.forEach(r -> { r.setEstado(EstadoReserva.COMPLETADA);
            historial.registrar("RESERVA", r.getId(), EstadoReserva.CONFIRMADA, EstadoReserva.COMPLETADA, "Completada automaticamente al finalizar el horario"); });
        return l.size();
    }

    private void cancelar(Reserva r, String detalle) {
        EstadoReserva ant = r.getEstado();
        r.setEstado(EstadoReserva.CANCELADA);
        r.setExpiraEn(null);
        r.getPagos().stream().filter(p -> p.getEstado() == EstadoPago.EN_REVISION).forEach(p -> {
            p.setEstado(EstadoPago.RECHAZADO); p.setMotivoRechazo("Reserva cancelada");
        });
        historial.registrar("RESERVA", r.getId(), ant, EstadoReserva.CANCELADA, detalle);
    }

    /** Reglas comunes: duracion 1-2 h, horas exactas, fecha valida, cancha activa, horario de atencion, capacidad y no cruce. */
    Cancha validarYBloquear(Long canchaId, LocalDate fecha, LocalTime inicio, LocalTime fin, Integer jugadores, Long excluirId, boolean esCliente) {
        RelojNegocio reloj = RelojNegocio.getInstance();
        if (inicio.getMinute() != 0 || fin.getMinute() != 0) throw new BusinessException("Las reservas se realizan en horas exactas");
        long horas = Duration.between(inicio, fin).toHours();
        if (!fin.isAfter(inicio) || horas < 1 || horas > 2) throw new BusinessException("La duracion permitida es de 1 o 2 horas");
        LocalDate hoy = reloj.hoy();
        if (fecha.isBefore(hoy) || (fecha.isEqual(hoy) && !inicio.isAfter(reloj.horaActual()))) {
            throw new BusinessException("No se puede reservar en una fecha u hora pasada");
        }
        if (esCliente && fecha.isAfter(hoy.plusDays(parametros.anticipacionDias()))) {
            throw new BusinessException("Solo se puede reservar con hasta " + parametros.anticipacionDias() + " dias de anticipacion");
        }
        // Bloqueo pesimista: dos solicitudes simultaneas a la misma cancha se ejecutan en serie
        Cancha c = canchas.bloquearPorId(canchaId).orElseThrow(() -> BusinessException.notFound("Cancha no encontrada"));
        if (c.getEstado() != EstadoCancha.ACTIVA) throw new BusinessException("La cancha no esta disponible (" + c.getEstado().name() + ")");
        if (inicio.isBefore(c.getHoraApertura()) || fin.isAfter(c.getHoraCierre())) {
            throw new BusinessException("El horario debe estar entre " + c.getHoraApertura() + " y " + c.getHoraCierre());
        }
        if (jugadores > c.getCapacidad()) throw new BusinessException("La cancha admite como maximo " + c.getCapacidad() + " jugadores");
        if (reservas.contarSolapadas(c.getId(), fecha, inicio, fin, CanchaService.ACTIVAS, excluirId) > 0
                || bloqueos.contarSolapados(c.getId(), fecha, inicio, fin) > 0) {
            throw BusinessException.conflict(MSG_OCUPADO);
        }
        return c;
    }

    Reserva buscar(Long id) { return reservas.findById(id).orElseThrow(() -> BusinessException.notFound("Reserva no encontrada")); }

    void verificarPropietario(Reserva r) {
        UsuarioPrincipal p = SecurityUtils.actual();
        if (!p.esAdmin() && (r.getUsuario() == null || !r.getUsuario().getId().equals(p.getId()))) {
            throw BusinessException.forbidden("No tiene acceso a esta reserva");
        }
    }

    private String generarCodigo(LocalDate fecha) {
        String codigo;
        do {
            codigo = "GR-" + fecha.format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" + String.format("%04d", RANDOM.nextInt(10000));
        } while (reservas.existsByCodigo(codigo));
        return codigo;
    }

    private String limpiar(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
