package pe.golazo.reservas.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.golazo.reservas.dto.CanchaDtos.*;
import pe.golazo.reservas.enums.TipoCancha;
import pe.golazo.reservas.service.CanchaService;

import java.util.List;

@RestController
@Tag(name = "Canchas", description = "Consulta publica y gestion de canchas (RF-04)")
public class CanchaController {
    private final CanchaService service;
    public CanchaController(CanchaService service) { this.service = service; }

    @GetMapping("/api/canchas")
    @Operation(summary = "Listar canchas activas, opcionalmente por tipo")
    public List<CanchaResponse> activas(@RequestParam(required = false) TipoCancha tipo) { return service.listarActivas(tipo); }

    @GetMapping("/api/canchas/{id}")
    @Operation(summary = "Mostrar una cancha (show)")
    public CanchaResponse show(@PathVariable Long id) { return service.obtener(id); }

    @GetMapping("/api/admin/canchas")
    @Operation(summary = "[ADMIN] Listar todas las canchas")
    public List<CanchaResponse> todas() { return service.listarTodas(); }

    @PostMapping("/api/admin/canchas") @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "[ADMIN] Crear cancha (create)")
    public CanchaResponse create(@Valid @RequestBody CanchaRequest r) { return service.crear(r); }

    @PutMapping("/api/admin/canchas/{id}")
    @Operation(summary = "[ADMIN] Actualizar cancha (update)")
    public CanchaResponse update(@PathVariable Long id, @Valid @RequestBody CanchaRequest r) { return service.actualizar(id, r); }

    @PatchMapping("/api/admin/canchas/{id}/estado")
    @Operation(summary = "[ADMIN] Activar, poner en mantenimiento o desactivar")
    public CanchaResponse estado(@PathVariable Long id, @Valid @RequestBody EstadoRequest r) { return service.cambiarEstado(id, r.estado()); }

    @DeleteMapping("/api/admin/canchas/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "[ADMIN] Eliminar cancha sin reservas (delete)")
    public void delete(@PathVariable Long id) { service.eliminar(id); }
}
