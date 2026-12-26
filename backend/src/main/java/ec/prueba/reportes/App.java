package ec.prueba.reportes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // permite las tareas que se ejecutan solas (@Scheduled)
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
