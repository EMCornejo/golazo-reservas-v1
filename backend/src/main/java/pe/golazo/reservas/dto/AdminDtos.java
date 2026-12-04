package pe.golazo.reservas.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class AdminDtos {
    private AdminDtos() {}

    public record DashboardResponse(long reservasHoy, double ocupacionHoy, long pagosPendientes, BigDecimal ingresosHoy,
                                    long clientesRegistrados, long canchasActivas,
                                    List<ReservaDtos.ReservaResponse> proximasReservas) {}

    public record OcupacionItem(String cancha, long reservas, long horasReservadas, long horasDisponibles, double porcentaje) {}

    public record IngresoItem(String concepto, long cantidad, BigDecimal monto) {}

    public record ReporteResponse(String desde, String hasta, List<OcupacionItem> ocupacion,
                                  List<IngresoItem> ingresosPorCancha, List<IngresoItem> ingresosPorMedio,
                                  BigDecimal totalIngresos) {}

    public record ParametroItem(String clave, String valor, String descripcion) {}

    public record ParametrosRequest(Map<String, @NotBlank String> valores) {}
}
