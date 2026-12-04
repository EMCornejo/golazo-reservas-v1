package pe.golazo.reservas.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.golazo.reservas.dto.AuthDtos.*;
import pe.golazo.reservas.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion", description = "Registro, inicio de sesion (JWT) y perfil")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/registro") @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar cliente (RF-01)")
    public AuthResponse registro(@Valid @RequestBody RegistroRequest r) { return service.registrar(r); }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion y obtener token JWT (RF-02)")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) { return service.login(r); }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario autenticado")
    public UsuarioResponse me() { return service.yo(); }
}
