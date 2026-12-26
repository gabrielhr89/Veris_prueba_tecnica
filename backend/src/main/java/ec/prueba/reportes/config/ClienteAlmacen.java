package ec.prueba.reportes.config;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

// Crea el cliente para guardar archivos (S3).
@Configuration
public class ClienteAlmacen {

    @Value("${app.almacen-direccion}")
    private String direccion;

    @Bean
    public S3Client s3() {
        return S3Client.builder()
                .endpointOverride(URI.create(direccion)) // apunta a S3Mock
                .region(Region.US_EAST_1)
                .forcePathStyle(true) // necesario con el emulador
                // Igual que en la cola: en AWS se usa un rol de IAM, sin claves.
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")))
                .build();
    }
}
