package pe.golazo.reservas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.dto.ReservaDtos.*;
import pe.golazo.reservas.entity.Bloqueo;
import pe.golazo.reservas.entity.Cancha;
import pe.golazo.reservas.entity.Reserva;
import pe.golazo.reservas.enums.EstadoCancha;
import pe.golazo.reservas.enums.EstadoFranja;
import pe.golazo.reservas.enums.TipoCancha;
import pe.golazo.reservas.pattern.decorator.CalculadoraTarifa;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;
import pe.golazo.reservas.repository.BloqueoRepository;
import pe.golazo.reservas.repository.CanchaRepository;
import pe.golazo.reservas.repository.ReservaRepository;
import pe.golazo.reservas.security.UsuarioPrincipal;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** RF-05: franjas de una hora por cancha: Disponible, Ocupada, Bloqueada, Mi reserva o Pasada. */
@Service
public class DisponibilidadService {
    private final CanchaRepository canchas;
    private final ReservaRepository reservas;
    private final BloqueoRepository bloqueos;
    private final TarifaService tarifas;

    public DisponibilidadService(CanchaRepository canchas, ReservaRepository reservas, BloqueoRepository bloqueos, TarifaService tarifas) {
        this.canchas = canchas; this.reservas = reservas; this.bloqueos = bloqueos; this.tarifas = tarifas;
    }

    @Transactional(readOnly = true)
    public DisponibilidadResponse consultar(LocalDate fecha, TipoCancha tipo, UsuarioPrincipal usuario) {
        List<Cancha> lista = tipo == null ? canchas.findByEstadoOrderByNombre(EstadoCancha.ACTIVA)
                : canchas.findByTipoAndEstadoOrderByNombre(tipo, EstadoCancha.ACTIVA);
        List<Reserva> activas = reservas.findActivasPorFecha(fecha, CanchaService.ACTIVAS);
        List<Bloqueo> bloq = bloqueos.findByFecha(fecha);
        RelojNegocio reloj = RelojNegocio.getInstance();
        CalculadoraTarifa calc = tarifas.calculadora();

        List<CanchaDisponibilidad> resultado = new ArrayList<>();
        for (Cancha c : lista) {
            List<FranjaResponse> franjas = new ArrayList<>();
            for (LocalTime h = c.getHoraApertura(); h.isBefore(c.getHoraCierre()); h = h.plusHours(1)) {
                final LocalTime ini = h, fin = h.plusHours(1);
                EstadoFranja estado;
                boolean pasada = fecha.isBefore(reloj.hoy()) || (fecha.isEqual(reloj.hoy()) && !ini.isAfter(reloj.horaActual()));
                Reserva ocupante = activas.stream().filter(r -> r.getCancha().getId().equals(c.getId())
                        && r.getHoraInicio().isBefore(fin) && r.getHoraFin().isAfter(ini)).findFirst().orElse(null);
                boolean bloqueada = bloq.stream().anyMatch(b -> b.getCancha().getId().equals(c.getId())
                        && b.getHoraInicio().isBefore(fin) && b.getHoraFin().isAfter(ini));
                if (ocupante != null && usuario != null && ocupante.getUsuario() != null && ocupante.getUsuario().getId().equals(usuario.getId())) {
                    estado = EstadoFranja.MI_RESERVA;
                } else if (bloqueada) estado = EstadoFranja.BLOQUEADA;
                else if (ocupante != null) estado = EstadoFranja.OCUPADA;
                else if (pasada) estado = EstadoFranja.PASADA;
                else estado = EstadoFranja.DISPONIBLE;
                franjas.add(new FranjaResponse(ini, fin, estado, calc.calcular(c, ini, fin)));
                if (fin.equals(LocalTime.MIDNIGHT)) break;
            }
            resultado.add(new CanchaDisponibilidad(c.getId(), c.getNombre(), c.getTipo().name(), c.getCapacidad(), c.getTarifaHora(), franjas));
        }
        return new DisponibilidadResponse(fecha, tipo == null ? null : tipo.name(), resultado);
    }
}
