package pe.golazo.reservas.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Trazabilidad de cambios de estado de reservas y pagos (RNF-06). */
@Entity
@Table(name = "historial_estados")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HistorialEstado {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20)
    private String entidad;
    @Column(nullable = false)
    private Long entidadId;
    @Column(length = 30)
    private String estadoAnterior;
    @Column(nullable = false, length = 30)
    private String estadoNuevo;
    @Column(nullable = false, length = 120)
    private String usuario;
    @Column(length = 250)
    private String detalle;
    @Builder.Default
    private LocalDateTime fecha = LocalDateTime.now();
}
