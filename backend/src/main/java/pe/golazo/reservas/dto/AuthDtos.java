package pe.golazo.reservas.dto;

import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no valido") String correo,
            @NotBlank(message = "La contrasena es obligatoria") String password) {}

    public record RegistroRequest(
            @NotBlank @Size(min = 2, max = 80) @Pattern(regexp = "^[\\p{L} ]+$", message = "Solo letras") String nombres,
            @NotBlank @Size(min = 2, max = 80) @Pattern(regexp = "^[\\p{L} ]+$", message = "Solo letras") String apellidos,
            @NotBlank @Pattern(regexp = "^\\d{8}$", message = "El DNI debe tener 8 digitos") String dni,
            @NotBlank @Pattern(regexp = "^9\\d{8}$", message = "El celular debe tener 9 digitos e iniciar en 9") String celular,
            @NotBlank @Email(message = "Correo no valido") @Size(max = 120) String correo,
            @NotBlank @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$", message = "Minimo 8 caracteres, con letra y numero") String password,
            @AssertTrue(message = "Debe aceptar los terminos y condiciones") boolean aceptaTerminos) {}

    public record UsuarioResponse(Long id, String nombres, String apellidos, String dni, String celular,
                                  String correo, String rol, String fechaRegistro) {}

    public record AuthResponse(String token, String tipo, long expiraEnMs, UsuarioResponse usuario) {}
}
