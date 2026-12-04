package pe.golazo.reservas.dto;

import jakarta.validation.constraints.*;
import pe.golazo.reservas.enums.EstadoCancha;
import pe.golazo.reservas.enums.TipoCancha;

import java.math.BigDecimal;
import java.time.LocalTime;

public final class CanchaDtos {
    private CanchaDtos() {}

    public record CanchaRequest(
            @NotBlank @Size(min = 3, max = 60) String nombre,
            @NotNull TipoCancha tipo,
            @NotNull @Min(2) @Max(30) Integer capacidad,
            @NotNull @DecimalMin(value = "1.00") @Digits(integer = 6, fraction = 2) BigDecimal tarifaHora,
            @NotNull LocalTime horaApertura,
            @NotNull LocalTime horaCierre,
            @NotNull EstadoCancha estado,
            @Size(max = 500) String descripcion) {}

    public record CanchaResponse(Long id, String nombre, TipoCancha tipo, Integer capacidad, BigDecimal tarifaHora,
                                 LocalTime horaApertura, LocalTime horaCierre, EstadoCancha estado, String descripcion) {}

    public record EstadoRequest(@NotNull EstadoCancha estado) {}
}
