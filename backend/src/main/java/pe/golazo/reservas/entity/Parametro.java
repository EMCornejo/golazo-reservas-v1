package pe.golazo.reservas.entity;

import jakarta.persistence.*;
import lombok.*;

/** Parametros de negocio configurables por el administrador sin modificar el codigo. */
@Entity
@Table(name = "parametros")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Parametro {
    @Id @Column(length = 50)
    private String clave;
    @Column(nullable = false, length = 50)
    private String valor;
    @Column(length = 200)
    private String descripcion;
}
