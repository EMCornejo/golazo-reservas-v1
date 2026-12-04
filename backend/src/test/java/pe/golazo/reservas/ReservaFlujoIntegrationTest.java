package pe.golazo.reservas;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pe.golazo.reservas.pattern.singleton.RelojNegocio;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ReservaFlujoIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    private String login(String correo, String pass) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"password\":\"" + pass + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + om.readTree(body).get("token").asText();
    }

    @Test
    void flujoCompletoReservaPagoValidacionYCruce() throws Exception {
        String cliente = login("cliente@golazo.pe", "Cliente2026");
        String admin = login("admin@golazo.pe", "Admin2026");
        LocalDate fecha = RelojNegocio.getInstance().hoy().plusDays(3);
        String reserva = "{\"canchaId\":4,\"fecha\":\"" + fecha + "\",\"horaInicio\":\"19:00\",\"horaFin\":\"21:00\",\"jugadores\":10,\"nombreEquipo\":\"Test FC\"}";

        String creada = mvc.perform(post("/api/reservas").header("Authorization", cliente).contentType(MediaType.APPLICATION_JSON).content(reserva))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(120.00))
                .andExpect(jsonPath("$.adelanto").value(60.00))
                .andExpect(jsonPath("$.estado").value("PENDIENTE_PAGO"))
                .andReturn().getResponse().getContentAsString();
        long id = om.readTree(creada).get("id").asLong();

        // Mismo horario superpuesto -> 409 (RF-07)
        String solapada = reserva.replace("19:00", "20:00").replace("21:00", "21:00");
        mvc.perform(post("/api/reservas").header("Authorization", cliente).contentType(MediaType.APPLICATION_JSON).content(solapada))
                .andExpect(status().isConflict());

        // Cliente no puede entrar al panel admin (RF-03)
        mvc.perform(get("/api/admin/dashboard").header("Authorization", cliente)).andExpect(status().isForbidden());

        // Pago Yape sin numero de operacion -> 400
        mvc.perform(post("/api/reservas/" + id + "/pagos").header("Authorization", cliente).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":60,\"medio\":\"YAPE\",\"fechaPago\":\"" + RelojNegocio.getInstance().hoy() + "\"}"))
                .andExpect(status().isBadRequest());

        String pago = mvc.perform(post("/api/reservas/" + id + "/pagos").header("Authorization", cliente).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\":60,\"medio\":\"YAPE\",\"numeroOperacion\":\"YP123456\",\"fechaPago\":\"" + RelojNegocio.getInstance().hoy() + "\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long pagoId = om.readTree(pago).get("id").asLong();

        mvc.perform(patch("/api/admin/pagos/" + pagoId + "/validar").header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("VALIDADO"));

        JsonNode det = om.readTree(mvc.perform(get("/api/reservas/" + id).header("Authorization", cliente))
                .andReturn().getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertEquals("CONFIRMADA", det.get("estado").asText());
        org.junit.jupiter.api.Assertions.assertEquals("ADELANTO", det.get("estadoPago").asText());
        org.junit.jupiter.api.Assertions.assertTrue(det.get("historial").size() >= 3);
    }

    @Test
    void registroValidaDniYCelular() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombres\":\"Ana\",\"apellidos\":\"Perez\",\"dni\":\"123\",\"celular\":\"812345678\",\"correo\":\"ana@x.pe\",\"password\":\"abc12345\",\"aceptaTerminos\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.dni").exists())
                .andExpect(jsonPath("$.campos.celular").exists());
    }
}
