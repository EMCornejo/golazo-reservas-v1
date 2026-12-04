package pe.golazo.reservas.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.golazo.reservas.enums.EstadoPagoReserva;
import pe.golazo.reservas.enums.EstadoReserva;
import pe.golazo.reservas.enums.OrigenReserva;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reservas", indexes = @Index(name = "idx_reserva_cancha_fecha", columnList = "cancha_id, fecha"))
@NamedQueries({
    @NamedQuery(name = "Reserva.contarSolapadas",
        query = "SELECT COUNT(r) FROM Reserva r WHERE r.cancha.id = :canchaId AND r.fecha = :fecha " +
                "AND r.estado IN :estados AND r.horaInicio < :fin AND r.horaFin > :inicio AND (:excluirId IS NULL OR r.id <> :excluirId)"),
    @NamedQuery(name = "Reserva.ingresosPorCancha",
        query = "SELECT r.cancha.nombre, COUNT(r), SUM(r.total) FROM Reserva r WHERE r.fecha BETWEEN :desde AND :hasta " +
                "AND r.estado IN (pe.golazo.reservas.enums.EstadoReserva.CONFIRMADA, pe.golazo.reservas.enums.EstadoReserva.COMPLETADA) " +
                "GROUP BY r.cancha.nombre ORDER BY r.cancha.nombre")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Reserva {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "usuario_id")
    private Usuario usuario;
    @Column(length = 120)
    private String clientePresencial;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "cancha_id")
    private Cancha cancha;
    @Column(nullable = false)
    private LocalDate fecha;
    @Column(nullable = false)
    private LocalTime horaInicio;
    @Column(nullable = false)
    private LocalTime horaFin;
    @Column(nullable = false)
    private Integer jugadores;
    @Column(length = 60)
    private String nombreEquipo;
    @Column(length = 300)
    private String observaciones;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal adelanto;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal saldo;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private EstadoReserva estado;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private EstadoPagoReserva estadoPago;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10)
    private OrigenReserva origen;
    private LocalDateTime expiraEn;
    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    @Version
    private Long version;
    @OneToMany(mappedBy = "reserva", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Pago> pagos = new ArrayList<>();
}
