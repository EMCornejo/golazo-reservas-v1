package pe.golazo.reservas.pattern.decorator;

import pe.golazo.reservas.entity.Cancha;

import java.math.BigDecimal;
import java.time.LocalTime;

/** Componente del patron DECORATOR: calcula el importe de una reserva. */
public interface CalculadoraTarifa {
    BigDecimal calcular(Cancha cancha, LocalTime inicio, LocalTime fin);
}
