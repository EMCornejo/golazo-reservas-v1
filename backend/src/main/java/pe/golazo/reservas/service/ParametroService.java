package pe.golazo.reservas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.dto.AdminDtos.ParametroItem;
import pe.golazo.reservas.entity.Parametro;
import pe.golazo.reservas.exception.BusinessException;
import pe.golazo.reservas.repository.ParametroRepository;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Parametros de negocio configurables (adelanto, retencion, anticipacion, cancelacion, recargo nocturno). */
@Service
public class ParametroService {
    public static final String ADELANTO_PCT = "adelanto_pct";
    public static final String RETENCION_MIN = "retencion_min";
    public static final String ANTICIPACION_DIAS = "anticipacion_max_dias";
    public static final String CANCELACION_HORAS = "cancelacion_horas";
    public static final String RECARGO_NOCTURNO_PCT = "recargo_nocturno_pct";
    public static final String HORA_NOCTURNA = "hora_nocturna";

    public static final Map<String, String[]> DEFAULTS = new LinkedHashMap<>();
    static {
        DEFAULTS.put(ADELANTO_PCT, new String[]{"50", "Adelanto requerido (% del total de la reserva)"});
        DEFAULTS.put(RETENCION_MIN, new String[]{"30", "Tiempo de retencion de una reserva Pendiente de pago (minutos)"});
        DEFAULTS.put(ANTICIPACION_DIAS, new String[]{"30", "Anticipacion maxima para reservar (dias)"});
        DEFAULTS.put(CANCELACION_HORAS, new String[]{"24", "Plazo minimo de cancelacion por el cliente (horas antes del inicio)"});
        DEFAULTS.put(RECARGO_NOCTURNO_PCT, new String[]{"0", "Recargo por iluminacion nocturna (% por hora)"});
        DEFAULTS.put(HORA_NOCTURNA, new String[]{"18:00", "Hora desde la que aplica el recargo nocturno (HH:mm)"});
    }

    private final ParametroRepository repo;
    public ParametroService(ParametroRepository repo) { this.repo = repo; }

    private String valor(String clave) {
        return repo.findById(clave).map(Parametro::getValor).orElse(DEFAULTS.get(clave)[0]);
    }

    public int adelantoPct() { return Integer.parseInt(valor(ADELANTO_PCT)); }
    public int retencionMin() { return Integer.parseInt(valor(RETENCION_MIN)); }
    public int anticipacionDias() { return Integer.parseInt(valor(ANTICIPACION_DIAS)); }
    public int cancelacionHoras() { return Integer.parseInt(valor(CANCELACION_HORAS)); }
    public BigDecimal recargoNocturnoPct() { return new BigDecimal(valor(RECARGO_NOCTURNO_PCT)); }
    public LocalTime horaNocturna() { return LocalTime.parse(valor(HORA_NOCTURNA)); }

    @Transactional(readOnly = true)
    public List<ParametroItem> listar() {
        return DEFAULTS.entrySet().stream()
                .map(e -> new ParametroItem(e.getKey(), valor(e.getKey()), e.getValue()[1])).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<ParametroItem> actualizar(Map<String, String> valores) {
        valores.forEach((clave, valor) -> {
            if (!DEFAULTS.containsKey(clave)) throw new BusinessException("Parametro desconocido: " + clave);
            validar(clave, valor.trim());
            Parametro p = repo.findById(clave).orElse(new Parametro(clave, valor, DEFAULTS.get(clave)[1]));
            p.setValor(valor.trim());
            repo.save(p);
        });
        return listar();
    }

    private void validar(String clave, String v) {
        try {
            switch (clave) {
                case HORA_NOCTURNA -> LocalTime.parse(v);
                case RECARGO_NOCTURNO_PCT -> { if (new BigDecimal(v).compareTo(BigDecimal.ZERO) < 0 || new BigDecimal(v).compareTo(BigDecimal.valueOf(100)) > 0) throw new NumberFormatException(); }
                case ADELANTO_PCT -> { int n = Integer.parseInt(v); if (n < 0 || n > 100) throw new NumberFormatException(); }
                default -> { int n = Integer.parseInt(v); if (n < 0 || n > 1000) throw new NumberFormatException(); }
            }
        } catch (RuntimeException e) {
            throw new BusinessException("Valor no valido para " + clave + ": " + v);
        }
    }
}
