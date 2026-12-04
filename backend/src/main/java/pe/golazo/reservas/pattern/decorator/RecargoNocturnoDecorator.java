package pe.golazo.reservas.pattern.decorator;

import pe.golazo.reservas.entity.Cancha;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Decorador concreto: aplica un recargo porcentual a cada hora que empieza desde la hora
 * nocturna configurada (uso de iluminacion). Con porcentaje 0 no altera la tarifa.
 */
public class RecargoNocturnoDecorator extends TarifaDecorator {
    private final BigDecimal porcentaje;
    private final LocalTime desde;

    public RecargoNocturnoDecorator(CalculadoraTarifa envuelta, BigDecimal porcentaje, LocalTime desde) {
        super(envuelta); this.porcentaje = porcentaje; this.desde = desde;
    }

    @Override
    public BigDecimal calcular(Cancha cancha, LocalTime inicio, LocalTime fin) {
        BigDecimal base = envuelta.calcular(cancha, inicio, fin);
        if (porcentaje.signum() == 0) return base;
        BigDecimal recargo = BigDecimal.ZERO;
        for (LocalTime h = inicio; h.isBefore(fin); h = h.plusHours(1)) {
            if (!h.isBefore(desde)) {
                recargo = recargo.add(cancha.getTarifaHora().multiply(porcentaje).divide(BigDecimal.valueOf(100)));
            }
            if (h.equals(LocalTime.of(23, 0))) break;
        }
        return base.add(recargo);
    }
}
