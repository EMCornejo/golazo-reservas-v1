package pe.golazo.reservas.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.golazo.reservas.dto.PageResponse;
import pe.golazo.reservas.dto.PagoDtos.*;
import pe.golazo.reservas.dto.ReservaDtos.*;
import pe.golazo.reservas.enums.TipoCancha;
import pe.golazo.reservas.security.SecurityUtils;
import pe.golazo.reservas.service.DisponibilidadService;
import pe.golazo.reservas.service.PagoService;
import pe.golazo.reservas.service.ReservaService;

import java.time.LocalDate;

@RestController
@Tag(name = "Cliente - Reservas", description = "Disponibilidad, reservas y pagos del cliente")
public class ReservaController {
    private final ReservaService reservas;
    private final DisponibilidadService disponibilidad;
    private final PagoService pagos;

    public ReservaController(ReservaService reservas, DisponibilidadService disponibilidad, PagoService pagos) {
        this.reservas = reservas; this.disponibilidad = disponibilidad; this.pagos = pagos;
    }

    @GetMapping("/api/disponibilidad")
    @Operation(summary = "Disponibilidad por fecha y tipo (RF-05)")
    public DisponibilidadResponse disponibilidad(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                                 @RequestParam(required = false) TipoCancha tipo) {
        return disponibilidad.consultar(fecha, tipo, SecurityUtils.actual());
    }

    @PostMapping("/api/reservas") @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar reserva (RF-06/07/08). Responde 409 si el horario fue tomado")
    public ReservaResponse crear(@Valid @RequestBody ReservaRequest r) { return reservas.crear(r); }

    @GetMapping("/api/reservas/mis")
    @Operation(summary = "Historial paginado del cliente (RF-11)")
    public PageResponse<ReservaResponse> mis(@PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.of(reservas.misReservas(pageable));
    }

    @GetMapping("/api/reservas/{id}")
    @Operation(summary = "Detalle de una reserva propia")
    public ReservaResponse detalle(@PathVariable Long id) { return reservas.detalle(id); }

    @PatchMapping("/api/reservas/{id}/cancelar")
    @Operation(summary = "Cancelar reserva propia dentro del plazo (RF-10)")
    public ReservaResponse cancelar(@PathVariable Long id, @Valid @RequestBody(required = false) CancelarRequest r) {
        return reservas.cancelarCliente(id, r == null ? null : r.motivo());
    }

    @PostMapping("/api/reservas/{id}/pagos") @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Informar pago de una reserva (RF-13)")
    public PagoResponse pagar(@PathVariable Long id, @Valid @RequestBody PagoRequest r) { return pagos.registrar(id, r); }
}
