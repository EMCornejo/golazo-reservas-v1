package pe.golazo.reservas.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.dto.AdminDtos.*;
import pe.golazo.reservas.entity.Cancha;
import pe.golazo.reservas.enums.*;
import pe.golazo.reservas.exception.BusinessException;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;
import pe.golazo.reservas.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** RF-15 (Dashboard) y RF-17 (reportes de ocupacion e ingresos). */
@Service
public class ReporteService {
    private final ReporteRepository reportes;
    private final ReservaRepository reservas;
    private final PagoRepository pagos;
    private final CanchaRepository canchas;
    private final UsuarioRepository usuarios;
    private final Mapper mapper;

    public ReporteService(ReporteRepository reportes, ReservaRepository reservas, PagoRepository pagos, CanchaRepository canchas,
                          UsuarioRepository usuarios, Mapper mapper) {
        this.reportes = reportes; this.reservas = reservas; this.pagos = pagos; this.canchas = canchas; this.usuarios = usuarios; this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        LocalDate hoy = RelojNegocio.getInstance().hoy();
        List<EstadoReserva> estados = List.of(EstadoReserva.PENDIENTE_PAGO, EstadoReserva.PAGO_EN_REVISION, EstadoReserva.CONFIRMADA, EstadoReserva.COMPLETADA);
        long reservasHoy = reservas.countByFechaAndEstadoIn(hoy, estados);
        var ocup = ocupacion(hoy, hoy);
        long horasRes = ocup.stream().mapToLong(OcupacionItem::horasReservadas).sum();
        long horasDisp = ocup.stream().mapToLong(OcupacionItem::horasDisponibles).sum();
        BigDecimal ingresos = pagos.ingresosValidadosEntre(hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay().minusNanos(1));
        var proximas = reservas.filtrar(null, hoy, null, PageRequest.of(0, 50, Sort.by("horaInicio")))
                .map(r -> mapper.reserva(r, false)).getContent().stream()
                .filter(r -> !r.estado().equals("CANCELADA")).toList();
        return new DashboardResponse(reservasHoy, horasDisp == 0 ? 0 : redondear(horasRes * 100.0 / horasDisp),
                pagos.countByEstado(EstadoPago.EN_REVISION), ingresos, usuarios.countByRol(Rol.CLIENTE),
                canchas.findByEstadoOrderByNombre(EstadoCancha.ACTIVA).size(), proximas);
    }

    @Transactional(readOnly = true)
    public ReporteResponse reporte(LocalDate desde, LocalDate hasta) {
        if (hasta.isBefore(desde)) throw new BusinessException("La fecha final debe ser posterior a la inicial");
        if (ChronoUnit.DAYS.between(desde, hasta) > 366) throw new BusinessException("El rango maximo es de un ano");
        List<IngresoItem> porCancha = reportes.ingresosPorCancha(desde, hasta).stream()
                .map(o -> new IngresoItem((String) o[0], ((Number) o[1]).longValue(), (BigDecimal) o[2])).toList();
        List<IngresoItem> porMedio = reportes.ingresosPorMedio(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay().minusNanos(1)).stream()
                .map(o -> new IngresoItem(((MedioPago) o[0]).name(), ((Number) o[1]).longValue(), (BigDecimal) o[2])).toList();
        BigDecimal total = porMedio.stream().map(IngresoItem::monto).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ReporteResponse(desde.toString(), hasta.toString(), ocupacion(desde, hasta), porCancha, porMedio, total);
    }

    private List<OcupacionItem> ocupacion(LocalDate desde, LocalDate hasta) {
        long dias = ChronoUnit.DAYS.between(desde, hasta) + 1;
        Map<Long, long[]> horas = new HashMap<>(); // canchaId -> [reservas, horas]
        for (Object[] o : reportes.reservasConHoras(desde, hasta)) {
            long[] acc = horas.computeIfAbsent((Long) o[0], k -> new long[2]);
            acc[0]++;
            acc[1] += Duration.between((LocalTime) o[1], (LocalTime) o[2]).toHours();
        }
        List<OcupacionItem> items = new ArrayList<>();
        for (Cancha c : canchas.findAllByOrderByNombre()) {
            if (c.getEstado() == EstadoCancha.INACTIVA && !horas.containsKey(c.getId())) continue;
            long disp = Duration.between(c.getHoraApertura(), c.getHoraCierre()).toHours() * dias;
            long[] acc = horas.getOrDefault(c.getId(), new long[2]);
            items.add(new OcupacionItem(c.getNombre(), acc[0], acc[1], disp, disp == 0 ? 0 : redondear(acc[1] * 100.0 / disp)));
        }
        return items;
    }

    private double redondear(double v) { return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue(); }
}
