package pe.golazo.reservas.pattern.factory;

import pe.golazo.reservas.dto.PagoDtos.PagoRequest;
import pe.golazo.reservas.exception.BusinessException;

/** Transferencia, Yape y Plin: el numero de operacion es obligatorio (6 a 20 caracteres). */
public class ValidadorDigital implements ValidadorMedioPago {
    @Override
    public void validar(PagoRequest r) {
        String op = r.numeroOperacion();
        if (op == null || op.isBlank()) {
            throw new BusinessException("El numero de operacion es obligatorio para " + r.medio().name());
        }
        if (!op.trim().matches("^[A-Za-z0-9-]{6,20}$")) {
            throw new BusinessException("El numero de operacion debe tener entre 6 y 20 caracteres alfanumericos");
        }
    }
}
