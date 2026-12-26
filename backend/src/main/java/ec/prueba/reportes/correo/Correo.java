package ec.prueba.reportes.correo;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

// Envía el aviso. En local lo recibe Mailpit; en AWS sería SES.
@Component
public class Correo {

    private final JavaMailSender enviador;

    public Correo(JavaMailSender enviador) {
        this.enviador = enviador;
    }

    // Sin adjuntos ni datos de pacientes: el archivo se descarga entrando a la aplicación.
    public void avisar(long solicitudId, String[] destinatarios) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom("reportes@empresa.test");
        mensaje.setTo(destinatarios);
        mensaje.setSubject("Reporte " + solicitudId + " listo");
        mensaje.setText("El reporte " + solicitudId + " ya está listo.\n"
                + "Ingrese a http://localhost:4200 para descargarlo. Disponible por 7 días.");
        enviador.send(mensaje);
    }
}
