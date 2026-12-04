package pe.golazo.reservas.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.golazo.reservas.dto.AdminDtos.ParametroItem;
import pe.golazo.reservas.service.ParametroService;

import java.util.List;

@RestController
@Tag(name = "Parametros")
public class ParametroPublicoController {
    private final ParametroService service;
    public ParametroPublicoController(ParametroService service) { this.service = service; }

    @GetMapping("/api/parametros/publicos")
    @Operation(summary = "Reglas de reserva visibles para el cliente")
    public List<ParametroItem> publicos() { return service.listar(); }
}
