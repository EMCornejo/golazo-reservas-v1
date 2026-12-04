package pe.golazo.reservas.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.golazo.reservas.dto.AdminDtos.*;
import pe.golazo.reservas.dto.AuthDtos.UsuarioResponse;
import pe.golazo.reservas.dto.PageResponse;
import pe.golazo.reservas.dto.PagoDtos.*;
import pe.golazo.reservas.dto.ReservaDtos.*;
import pe.golazo.reservas.enums.EstadoPago;
import pe.golazo.reservas.enums.EstadoReserva;
import pe.golazo.reservas.service.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administrador", description = "Panel, reservas, pagos, bloqueos, clientes, reportes y parametros")
public class AdminController {
    private final ReservaService reservas;
    private final PagoService pagos;
    private final BloqueoService bloqueos;
    private final ClienteService clientes;
    private final ReporteService reportes;
    private final ParametroService parametros;

    public AdminController(ReservaService reservas, PagoService pagos, BloqueoService bloqueos, ClienteService clientes,
                           ReporteService reportes, ParametroService parametros) {
        this.reservas = reservas; this.pagos = pagos; this.bloqueos = bloqueos; this.clientes = clientes;
        this.reportes = reportes; this.parametros = parametros;
    }

    @GetMapping("/dashboard") @Operation(summary = "Indicadores del dia (RF-15)")
    public DashboardResponse dashboard() { return reportes.dashboard(); }

    @GetMapping("/reservas") @Operation(summary = "Listar y filtrar reservas paginadas (RF-16)")
    public PageResponse<ReservaResponse> reservas(@RequestParam(required = false) EstadoReserva estado,
                                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                                  @RequestParam(required = false) Long canchaId,
                                                  @PageableDefault(size = 10, sort = {"fecha", "horaInicio"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.of(reservas.filtrar(estado, fecha, canchaId, pageable));
    }

    @GetMapping("/reservas/{id}") @Operation(summary = "Detalle con pagos e historial de estados")
    public ReservaResponse detalle(@PathVariable Long id) { return reservas.detalle(id); }

    @PostMapping("/reservas") @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Reserva manual presencial (RF-12)")
    public ReservaResponse manual(@Valid @RequestBody ReservaManualRequest r) { return reservas.crearManual(r); }

    @PutMapping("/reservas/{id}") @Operation(summary = "Modificar o reprogramar reserva (RF-10)")
    public ReservaResponse modificar(@PathVariable Long id, @Valid @RequestBody ModificarReservaRequest r) { return reservas.modificar(id, r); }

    @PatchMapping("/reservas/{id}/cancelar") @Operation(summary = "Cancelar reserva (RF-10)")
    public ReservaResponse cancelar(@PathVariable Long id, @Valid @RequestBody(required = false) CancelarRequest r) {
        return reservas.cancelarAdmin(id, r == null ? null : r.motivo());
    }

    @PatchMapping("/reservas/{id}/completar") @Operation(summary = "Marcar reserva como completada")
    public ReservaResponse completar(@PathVariable Long id) { return reservas.completar(id); }

    @GetMapping("/pagos") @Operation(summary = "Listar pagos por estado (RF-16)")
    public PageResponse<PagoResponse> pagos(@RequestParam(required = false) EstadoPago estado,
                                            @PageableDefault(size = 10, sort = "fechaRegistro", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.of(pagos.filtrar(estado, pageable));
    }

    @PatchMapping("/pagos/{id}/validar") @Operation(summary = "Validar pago (RF-14)")
    public PagoResponse validar(@PathVariable Long id) { return pagos.validar(id); }

    @PatchMapping("/pagos/{id}/rechazar") @Operation(summary = "Rechazar pago con motivo (RF-14)")
    public PagoResponse rechazar(@PathVariable Long id, @Valid @RequestBody RechazoRequest r) { return pagos.rechazar(id, r.motivo()); }

    @GetMapping("/bloqueos") @Operation(summary = "Bloqueos vigentes")
    public List<BloqueoResponse> bloqueos() { return bloqueos.listar(); }

    @PostMapping("/bloqueos") @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Bloquear horario por mantenimiento (RF-12)")
    public BloqueoResponse bloquear(@Valid @RequestBody BloqueoRequest r) { return bloqueos.crear(r); }

    @DeleteMapping("/bloqueos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Eliminar bloqueo")
    public void desbloquear(@PathVariable Long id) { bloqueos.eliminar(id); }

    @GetMapping("/clientes") @Operation(summary = "Clientes registrados con busqueda (RF-16)")
    public PageResponse<UsuarioResponse> clientes(@RequestParam(required = false) String q,
                                                  @PageableDefault(size = 10, sort = "fechaRegistro", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.of(clientes.listar(q, pageable));
    }

    @GetMapping("/reportes") @Operation(summary = "Ocupacion e ingresos por periodo, cancha y medio (RF-17)")
    public ReporteResponse reporte(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reportes.reporte(desde, hasta);
    }

    @GetMapping("/parametros") @Operation(summary = "Parametros de negocio")
    public List<ParametroItem> parametros() { return parametros.listar(); }

    @PutMapping("/parametros") @Operation(summary = "Actualizar parametros de negocio")
    public List<ParametroItem> actualizarParametros(@Valid @RequestBody ParametrosRequest r) { return parametros.actualizar(r.valores()); }
}
