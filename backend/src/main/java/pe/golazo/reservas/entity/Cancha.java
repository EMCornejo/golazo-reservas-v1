package pe.golazo.reservas.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.golazo.reservas.enums.EstadoCancha;
import pe.golazo.reservas.enums.TipoCancha;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "canchas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cancha {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 60)
    private String nombre;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private TipoCancha tipo;
    @Column(nullable = false)
    private Integer capacidad;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaHora;
    @Column(nullable = false)
    private LocalTime horaApertura;
    @Column(nullable = false)
    private LocalTime horaCierre;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private EstadoCancha estado;
    @Column(length = 500)
    private String descripcion;
}
