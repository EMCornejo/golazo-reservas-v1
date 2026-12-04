package pe.golazo.reservas.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "bloqueos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bloqueo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "cancha_id")
    private Cancha cancha;
    @Column(nullable = false)
    private LocalDate fecha;
    @Column(nullable = false)
    private LocalTime horaInicio;
    @Column(nullable = false)
    private LocalTime horaFin;
    @Column(nullable = false, length = 200)
    private String motivo;
    @Column(length = 120)
    private String creadoPor;
    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();
}
