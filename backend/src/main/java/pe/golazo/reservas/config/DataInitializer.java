package pe.golazo.reservas.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.entity.*;
import pe.golazo.reservas.enums.*;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;
import pe.golazo.reservas.repository.*;
import pe.golazo.reservas.service.ParametroService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Carga datos iniciales (solo si la base esta vacia): administrador, cliente demo, 6 canchas y parametros. */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private final UsuarioRepository usuarios;
    private final CanchaRepository canchas;
    private final ParametroRepository parametros;
    private final ReservaRepository reservas;
    private final PasswordEncoder encoder;

    public DataInitializer(UsuarioRepository usuarios, CanchaRepository canchas, ParametroRepository parametros,
                           ReservaRepository reservas, PasswordEncoder encoder) {
        this.usuarios = usuarios; this.canchas = canchas; this.parametros = parametros; this.reservas = reservas; this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        ParametroService.DEFAULTS.forEach((k, v) -> {
            if (!parametros.existsById(k)) parametros.save(new Parametro(k, v[0], v[1]));
        });
        if (usuarios.count() > 0) return;

        usuarios.save(Usuario.builder().nombres("Administrador").apellidos("El Golazo").dni("10000001").celular("999000001")
                .correo("admin@golazo.pe").password(encoder.encode("Admin2026")).rol(Rol.ADMIN).build());
        Usuario cliente = usuarios.save(Usuario.builder().nombres("Carlos").apellidos("Ramirez Torres").dni("70123456").celular("987654321")
                .correo("cliente@golazo.pe").password(encoder.encode("Cliente2026")).rol(Rol.CLIENTE).build());

        LocalTime a = LocalTime.of(8, 0), c = LocalTime.of(23, 0);
        Cancha c1 = canchas.save(cancha("Cancha 1", TipoCancha.FUTBOL_7, 14, "80.00", a, c, "Grass sintetico, iluminacion LED"));
        canchas.save(cancha("Cancha 2", TipoCancha.FUTBOL_7, 14, "80.00", a, c, "Grass sintetico, tribuna lateral"));
        canchas.save(cancha("Cancha 3", TipoCancha.FUTBOL_7, 14, "75.00", a, c, "Grass sintetico"));
        canchas.save(cancha("Cancha 4", TipoCancha.FUTBOL_5, 10, "60.00", a, c, "Grass sintetico, techada"));
        canchas.save(cancha("Cancha 5", TipoCancha.FUTBOL_5, 10, "60.00", a, c, "Grass sintetico"));
        canchas.save(cancha("Losa Multiusos", TipoCancha.LOSA_MULTIUSOS, 12, "50.00", a, c, "Futsal, voley y basquet"));

        LocalDate manana = RelojNegocio.getInstance().hoy().plusDays(1);
        reservas.save(Reserva.builder().codigo("GR-DEMO-0001").usuario(cliente).cancha(c1).fecha(manana)
                .horaInicio(LocalTime.of(20, 0)).horaFin(LocalTime.of(21, 0)).jugadores(14).nombreEquipo("Los Halcones")
                .total(new BigDecimal("80.00")).adelanto(new BigDecimal("40.00")).saldo(new BigDecimal("80.00"))
                .estado(EstadoReserva.CONFIRMADA).estadoPago(EstadoPagoReserva.PENDIENTE).origen(OrigenReserva.WEB).build());
        log.info("Datos iniciales cargados. Admin: admin@golazo.pe / Admin2026 | Cliente: cliente@golazo.pe / Cliente2026");
    }

    private Cancha cancha(String n, TipoCancha t, int cap, String tarifa, LocalTime a, LocalTime c, String d) {
        return Cancha.builder().nombre(n).tipo(t).capacidad(cap).tarifaHora(new BigDecimal(tarifa))
                .horaApertura(a).horaCierre(c).estado(EstadoCancha.ACTIVA).descripcion(d).build();
    }
}
