package ec.prueba.reportes.config;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

// Crea el cliente para hablar con la cola.
@Configuration
public class ClienteCola {

    @Value("${app.cola-direccion}")
    private String direccion;

    @Bean
    public SqsClient sqs() {
        return SqsClient.builder()
                .endpointOverride(URI.create(direccion)) // apunta a ElasticMQ
                .region(Region.US_EAST_1)
                // El emulador acepta cualquier valor. En AWS no se ponen claves: se usa un rol de IAM.
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")))
                .build();
    }
}
