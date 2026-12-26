package ec.prueba.reportes.cola;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ec.prueba.reportes.bo.GeneracionBO;
import software.amazon.awssdk.services.sqs.model.Message;

// El "cocinero": revisa la cola y procesa como máximo 5 solicitudes a la vez.
@Component
public class Trabajador {

    private static final int MAXIMO = 5;
    private static final Logger log = LoggerFactory.getLogger(Trabajador.class);

    private final Cola cola;
    private final GeneracionBO generacionBO;
    private final ExecutorService hilos = Executors.newFixedThreadPool(MAXIMO);

    public Trabajador(Cola cola, GeneracionBO generacionBO) {
        this.cola = cola;
        this.generacionBO = generacionBO;
    }

    // Se ejecuta solo, 2 segundos después de terminar la vuelta anterior.
    @Scheduled(fixedDelay = 2000)
    public void revisar() {
        try {
            List<Future<?>> tareas = new ArrayList<>();
            for (Message mensaje : cola.recibir(MAXIMO)) {
                tareas.add(hilos.submit(() -> atender(mensaje)));
            }
            // Espera a que terminen antes de pedir más: así nunca hay más de 5.
            for (Future<?> tarea : tareas) {
                tarea.get();
            }
        } catch (Exception error) {
            log.warn("No se pudo revisar la cola: {}", error.getClass().getSimpleName());
        }
    }

    private void atender(Message mensaje) {
        long id = Long.parseLong(mensaje.body());
        if (generacionBO.procesar(id)) {
            cola.borrar(mensaje);
        }
    }
}
