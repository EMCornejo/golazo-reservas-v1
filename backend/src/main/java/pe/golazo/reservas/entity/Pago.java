package pe.golazo.reservas.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.golazo.reservas.enums.EstadoPago;
import pe.golazo.reservas.enums.MedioPago;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Pago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "reserva_id")
    private Reserva reserva;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private MedioPago medio;
    @Column(length = 20)
    private String numeroOperacion;
    @Column(nullable = false)
    private LocalDate fechaPago;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private EstadoPago estado;
    @Column(length = 250)
    private String motivoRechazo;
    @Column(length = 120)
    private String validadoPor;
    private LocalDateTime fechaValidacion;
    @Builder.Default
    private LocalDateTime fechaRegistro = LocalDateTime.now();
}
