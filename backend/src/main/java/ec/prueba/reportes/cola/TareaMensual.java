package ec.prueba.reportes.cola;

import java.time.LocalDate;
import java.time.ZoneId;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ec.prueba.reportes.dao.GeneracionDAO;

// Último día del mes: crea la solicitud de cada empresa y la deja en la cola.
@Component
public class TareaMensual {

    private static final Logger log = LoggerFactory.getLogger(TareaMensual.class);

    private final GeneracionDAO dao;
    private final Cola cola;

    public TareaMensual(GeneracionDAO dao, Cola cola) {
        this.dao = dao;
        this.cola = cola;
    }

    @Scheduled(cron = "${app.cron-mensual}", zone = "America/Guayaquil")
    public void crear() {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Guayaquil"));
        for (long id : dao.crearMensuales(hoy.withDayOfMonth(1), hoy.withDayOfMonth(hoy.lengthOfMonth()))) {
            cola.enviar(id);
            log.info("Solicitud mensual {} enviada a la cola", id);
        }
    }
}
