package pe.golazo.reservas.dto;

import jakarta.validation.constraints.*;
import pe.golazo.reservas.enums.MedioPago;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class PagoDtos {
    private PagoDtos() {}

    public record PagoRequest(
            @NotNull @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0") @Digits(integer = 6, fraction = 2) BigDecimal monto,
            @NotNull MedioPago medio,
            @Size(max = 20) String numeroOperacion,
            @NotNull @PastOrPresent(message = "La fecha de pago no puede ser posterior a hoy") LocalDate fechaPago) {}

    public record RechazoRequest(@NotBlank(message = "El motivo es obligatorio") @Size(min = 5, max = 250) String motivo) {}

    public record PagoResponse(Long id, Long reservaId, String reservaCodigo, String cliente, String cancha,
                               LocalDate fechaReserva, String horario, BigDecimal totalReserva, BigDecimal monto,
                               String medio, String numeroOperacion, LocalDate fechaPago, String estado,
                               String motivoRechazo, String validadoPor, String fechaValidacion, String fechaRegistro) {}
}
