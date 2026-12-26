package ec.prueba.reportes.cola;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;

// Deja, lee y borra mensajes de la cola.
@Component
public class Cola {

    private final SqsClient sqs;
    private final String nombre;

    public Cola(SqsClient sqs, @Value("${app.cola-nombre}") String nombre) {
        this.sqs = sqs;
        this.nombre = nombre;
    }

    // El mensaje lleva solo el número de solicitud, ningún dato de pacientes.
    public void enviar(long solicitudId) {
        sqs.sendMessage(pedido -> pedido.queueUrl(url()).messageBody(String.valueOf(solicitudId)));
    }

    // Trae hasta "maximo" mensajes. Mientras se procesan, quedan ocultos para los demás.
    public List<Message> recibir(int maximo) {
        return sqs.receiveMessage(pedido -> pedido.queueUrl(url()).maxNumberOfMessages(maximo).waitTimeSeconds(5))
                .messages();
    }

    // Solo se borra cuando ya se atendió: si no, la cola lo vuelve a entregar.
    public void borrar(Message mensaje) {
        sqs.deleteMessage(pedido -> pedido.queueUrl(url()).receiptHandle(mensaje.receiptHandle()));
    }

    private String url() {
        return sqs.getQueueUrl(pedido -> pedido.queueName(nombre)).queueUrl();
    }
}
