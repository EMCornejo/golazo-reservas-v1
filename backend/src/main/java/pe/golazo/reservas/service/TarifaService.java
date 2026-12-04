package pe.golazo.reservas.service;

import org.springframework.stereotype.Service;
import pe.golazo.reservas.entity.Cancha;
import pe.golazo.reservas.pattern.decorator.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;

/** Arma la cadena de decoradores de tarifa con los parametros vigentes. */
@Service
public class TarifaService {
    private final ParametroService parametros;
    public TarifaService(ParametroService parametros) { this.parametros = parametros; }

    public CalculadoraTarifa calculadora() {
        return new RedondeoDecorator(
                new RecargoNocturnoDecorator(new TarifaBase(), parametros.recargoNocturnoPct(), parametros.horaNocturna()));
    }

    public BigDecimal total(Cancha c, LocalTime inicio, LocalTime fin) { return calculadora().calcular(c, inicio, fin); }

    public BigDecimal adelanto(BigDecimal total) {
        return total.multiply(BigDecimal.valueOf(parametros.adelantoPct())).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
