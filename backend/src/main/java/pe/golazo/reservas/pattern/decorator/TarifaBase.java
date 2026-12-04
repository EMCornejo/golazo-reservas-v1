package pe.golazo.reservas.pattern.decorator;

import pe.golazo.reservas.entity.Cancha;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalTime;

/** Componente concreto: tarifa por hora x numero de horas. */
public class TarifaBase implements CalculadoraTarifa {
    @Override
    public BigDecimal calcular(Cancha cancha, LocalTime inicio, LocalTime fin) {
        long horas = Duration.between(inicio, fin).toHours();
        return cancha.getTarifaHora().multiply(BigDecimal.valueOf(horas));
    }
}
