package pe.golazo.reservas.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pe.golazo.reservas.service.ReservaService;

/** Automatizacion de procesos: libera reservas vencidas y completa las finalizadas cada minuto. */
@Component
public class ReservaScheduler {
    private static final Logger log = LoggerFactory.getLogger(ReservaScheduler.class);
    private final ReservaService reservas;
    public ReservaScheduler(ReservaService reservas) { this.reservas = reservas; }

    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void procesar() {
        int c = reservas.cancelarVencidas();
        int f = reservas.completarFinalizadas();
        if (c + f > 0) log.info("Scheduler: {} reservas vencidas canceladas, {} completadas", c, f);
    }
}
