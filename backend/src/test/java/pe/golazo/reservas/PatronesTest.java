package pe.golazo.reservas;

import org.junit.jupiter.api.Test;
import pe.golazo.reservas.dto.PagoDtos.PagoRequest;
import pe.golazo.reservas.entity.Cancha;
import pe.golazo.reservas.enums.MedioPago;
import pe.golazo.reservas.exception.BusinessException;
import pe.golazo.reservas.pattern.decorator.*;
import pe.golazo.reservas.pattern.factory.ValidadorPagoFactory;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class PatronesTest {
    private final Cancha cancha = Cancha.builder().tarifaHora(new BigDecimal("60.00")).build();

    @Test
    void tarifaBaseMultiplicaPorHoras() {
        CalculadoraTarifa calc = new RedondeoDecorator(new TarifaBase());
        assertEquals(new BigDecimal("120.00"), calc.calcular(cancha, LocalTime.of(10, 0), LocalTime.of(12, 0)));
    }

    @Test
    void recargoNocturnoSoloEnHorasDesdeLaHoraConfigurada() {
        CalculadoraTarifa calc = new RedondeoDecorator(new RecargoNocturnoDecorator(new TarifaBase(), new BigDecimal("10"), LocalTime.of(18, 0)));
        // 17-18 sin recargo (60) + 18-19 con recargo (66) = 126
        assertEquals(new BigDecimal("126.00"), calc.calcular(cancha, LocalTime.of(17, 0), LocalTime.of(19, 0)));
    }

    @Test
    void factoryExigeNumeroDeOperacionEnYape() {
        var factory = new ValidadorPagoFactory();
        var req = new PagoRequest(new BigDecimal("30"), MedioPago.YAPE, null, LocalDate.now());
        assertThrows(BusinessException.class, () -> factory.crear(MedioPago.YAPE).validar(req));
        assertDoesNotThrow(() -> factory.crear(MedioPago.EFECTIVO).validar(new PagoRequest(new BigDecimal("30"), MedioPago.EFECTIVO, null, LocalDate.now())));
        assertDoesNotThrow(() -> factory.crear(MedioPago.PLIN).validar(new PagoRequest(new BigDecimal("30"), MedioPago.PLIN, "OP123456", LocalDate.now())));
    }

    @Test
    void singletonDevuelveSiempreLaMismaInstancia() {
        assertSame(RelojNegocio.getInstance(), RelojNegocio.getInstance());
    }
}
