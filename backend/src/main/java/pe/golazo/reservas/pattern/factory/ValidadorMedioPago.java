package pe.golazo.reservas.pattern.factory;

import pe.golazo.reservas.dto.PagoDtos.PagoRequest;

/** Producto del patron Factory: valida reglas especificas de cada medio de pago. */
public interface ValidadorMedioPago {
    void validar(PagoRequest request);
}
