package pe.golazo.reservas.pattern.factory;

import pe.golazo.reservas.dto.PagoDtos.PagoRequest;
import pe.golazo.reservas.exception.BusinessException;

/** Efectivo: el numero de operacion es opcional, pero si se envia debe tener formato valido. */
public class ValidadorEfectivo implements ValidadorMedioPago {
    @Override
    public void validar(PagoRequest r) {
        String op = r.numeroOperacion();
        if (op != null && !op.isBlank() && !op.trim().matches("^[A-Za-z0-9-]{6,20}$")) {
            throw new BusinessException("El numero de operacion debe tener entre 6 y 20 caracteres alfanumericos");
        }
    }
}
