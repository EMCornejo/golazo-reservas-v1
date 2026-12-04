package pe.golazo.reservas.pattern.decorator;

import pe.golazo.reservas.entity.Cancha;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;

/** Decorador concreto: normaliza el importe a 2 decimales (soles y centimos). */
public class RedondeoDecorator extends TarifaDecorator {
    public RedondeoDecorator(CalculadoraTarifa envuelta) { super(envuelta); }

    @Override
    public BigDecimal calcular(Cancha cancha, LocalTime inicio, LocalTime fin) {
        return envuelta.calcular(cancha, inicio, fin).setScale(2, RoundingMode.HALF_UP);
    }
}
