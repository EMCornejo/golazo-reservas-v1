package pe.golazo.reservas.dto;

import jakarta.validation.constraints.*;
import pe.golazo.reservas.enums.EstadoFranja;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class ReservaDtos {
    private ReservaDtos() {}

    public record ReservaRequest(
            @NotNull Long canchaId,
            @NotNull LocalDate fecha,
            @NotNull LocalTime horaInicio,
            @NotNull LocalTime horaFin,
            @NotNull @Min(1) @Max(30) Integer jugadores,
            @Size(max = 60) String nombreEquipo,
            @Size(max = 300) String observaciones) {}

    public record ReservaManualRequest(
            @NotNull Long canchaId,
            @NotNull LocalDate fecha,
            @NotNull LocalTime horaInicio,
            @NotNull LocalTime horaFin,
            @NotNull @Min(1) @Max(30) Integer jugadores,
            @NotBlank @Size(max = 120) String clientePresencial,
            @Size(max = 60) String nombreEquipo,
            @Size(max = 300) String observaciones,
            boolean confirmada) {}

    public record ModificarReservaRequest(
            @NotNull Long canchaId,
            @NotNull LocalDate fecha,
            @NotNull LocalTime horaInicio,
            @NotNull LocalTime horaFin,
            @NotNull @Min(1) @Max(30) Integer jugadores,
            @Size(max = 300) String observaciones) {}

    public record CancelarRequest(@Size(max = 250) String motivo) {}

    public record PagoResumen(Long id, BigDecimal monto, String medio, String numeroOperacion, LocalDate fechaPago,
                              String estado, String motivoRechazo) {}

    public record HistorialResponse(String estadoAnterior, String estadoNuevo, String usuario, String detalle, String fecha) {}

    public record ReservaResponse(Long id, String codigo, Long canchaId, String canchaNombre, String canchaTipo,
                                  LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Integer jugadores,
                                  String nombreEquipo, String observaciones, BigDecimal total, BigDecimal adelanto,
                                  BigDecimal saldo, BigDecimal pagadoValidado, String estado, String estadoPago,
                                  String origen, String cliente, String clienteCorreo, String expiraEn, String fechaCreacion,
                                  boolean cancelable, List<PagoResumen> pagos, List<HistorialResponse> historial) {}

    public record FranjaResponse(LocalTime inicio, LocalTime fin, EstadoFranja estado, BigDecimal tarifa) {}

    public record CanchaDisponibilidad(Long canchaId, String nombre, String tipo, Integer capacidad,
                                       BigDecimal tarifaHora, List<FranjaResponse> franjas) {}

    public record DisponibilidadResponse(LocalDate fecha, String tipo, List<CanchaDisponibilidad> canchas) {}

    public record BloqueoRequest(@NotNull Long canchaId, @NotNull LocalDate fecha, @NotNull LocalTime horaInicio,
                                 @NotNull LocalTime horaFin, @NotBlank @Size(max = 200) String motivo) {}

    public record BloqueoResponse(Long id, Long canchaId, String canchaNombre, LocalDate fecha, LocalTime horaInicio,
                                  LocalTime horaFin, String motivo, String creadoPor) {}
}
