package pe.golazo.reservas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GolazoReservasApplication {
    public static void main(String[] args) {
        SpringApplication.run(GolazoReservasApplication.class, args);
    }
}
