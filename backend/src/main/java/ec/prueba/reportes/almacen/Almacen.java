package ec.prueba.reportes.almacen;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

// Guarda los archivos de los reportes.
@Component
public class Almacen {

    private final S3Client s3;
    private final String bucket;

    public Almacen(S3Client s3, @Value("${app.almacen-bucket}") String bucket) {
        this.s3 = s3;
        this.bucket = bucket;
    }

    // La ruta incluye la empresa, así los archivos de cada una quedan separados.
    public void guardar(int empresaId, long solicitudId, String contenido) {
        s3.putObject(pedido -> pedido.bucket(bucket).key(ruta(empresaId, solicitudId))
                .contentType("text/csv; charset=utf-8"), RequestBody.fromString(contenido));
    }

    public byte[] leer(int empresaId, long solicitudId) {
        return s3.getObjectAsBytes(pedido -> pedido.bucket(bucket).key(ruta(empresaId, solicitudId))).asByteArray();
    }

    private String ruta(int empresaId, long solicitudId) {
        return "reportes/" + empresaId + "/solicitud-" + solicitudId + ".csv";
    }
}
