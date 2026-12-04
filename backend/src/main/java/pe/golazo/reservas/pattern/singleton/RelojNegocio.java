package pe.golazo.reservas.pattern.singleton;

import java.time.*;

/**
 * Patron SINGLETON (implementacion clasica, thread-safe con holder idiom).
 * Unico punto de acceso a la hora oficial del negocio (America/Lima), para que todas las
 * reglas (fechas pasadas, retencion, plazo de cancelacion) usen la misma zona horaria,
 * sin importar la zona del servidor donde se despliegue la API.
 */
public final class RelojNegocio {
    private volatile Clock clock = Clock.system(ZoneId.of("America/Lima"));

    private RelojNegocio() {}

    private static final class Holder { private static final RelojNegocio INSTANCE = new RelojNegocio(); }

    public static RelojNegocio getInstance() { return Holder.INSTANCE; }

    public LocalDateTime ahora() { return LocalDateTime.now(clock); }
    public LocalDate hoy() { return LocalDate.now(clock); }
    public LocalTime horaActual() { return LocalTime.now(clock); }

    /** Solo para pruebas: permite fijar el reloj. */
    public void usarReloj(Clock nuevo) { this.clock = nuevo; }
}
