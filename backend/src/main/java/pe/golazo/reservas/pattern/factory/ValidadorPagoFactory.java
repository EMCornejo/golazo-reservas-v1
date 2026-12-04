package pe.golazo.reservas.pattern.factory;

import org.springframework.stereotype.Component;
import pe.golazo.reservas.enums.MedioPago;

import java.util.EnumMap;
import java.util.Map;

/**
 * Patron FACTORY: entrega el validador adecuado segun el medio de pago, de modo que
 * agregar un nuevo medio no obliga a modificar PagoService (principio abierto/cerrado).
 */
@Component
public class ValidadorPagoFactory {
    private final Map<MedioPago, ValidadorMedioPago> validadores = new EnumMap<>(MedioPago.class);

    public ValidadorPagoFactory() {
        ValidadorMedioPago digital = new ValidadorDigital();
        validadores.put(MedioPago.EFECTIVO, new ValidadorEfectivo());
        validadores.put(MedioPago.TRANSFERENCIA, digital);
        validadores.put(MedioPago.YAPE, digital);
        validadores.put(MedioPago.PLIN, digital);
    }

    public ValidadorMedioPago crear(MedioPago medio) {
        ValidadorMedioPago v = validadores.get(medio);
        if (v == null) throw new IllegalArgumentException("Medio de pago no soportado: " + medio);
        return v;
    }
}
