package pe.golazo.reservas.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.golazo.reservas.enums.Rol;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
@NamedQuery(name = "Usuario.buscarClientes",
        query = "SELECT u FROM Usuario u WHERE u.rol = pe.golazo.reservas.enums.Rol.CLIENTE AND " +
                "(LOWER(u.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR LOWER(u.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) " +
                "OR u.dni LIKE CONCAT('%', :texto, '%') OR LOWER(u.correo) LIKE LOWER(CONCAT('%', :texto, '%')))")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    private String nombres;
    @Column(nullable = false, length = 80)
    private String apellidos;
    @Column(nullable = false, unique = true, length = 8)
    private String dni;
    @Column(nullable = false, length = 9)
    private String celular;
    @Column(nullable = false, unique = true, length = 120)
    private String correo;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Rol rol;
    @Builder.Default
    private boolean activo = true;
    @Builder.Default
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    public String getNombreCompleto() { return nombres + " " + apellidos; }
}
