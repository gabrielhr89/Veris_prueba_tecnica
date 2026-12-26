package ec.prueba.reportes.bo;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ec.prueba.reportes.almacen.Almacen;
import ec.prueba.reportes.correo.Correo;
import ec.prueba.reportes.dao.GeneracionDAO;
import ec.prueba.reportes.dto.LineaReporte;

// BO: arma el reporte de una solicitud.
@Service
public class GeneracionBO {

    private static final Logger log = LoggerFactory.getLogger(GeneracionBO.class);

    private final GeneracionDAO dao;
    private final Almacen almacen;

    private final Correo correo;

    public GeneracionBO(GeneracionDAO dao, Almacen almacen, Correo correo) {
        this.dao = dao;
        this.almacen = almacen;
        this.correo = correo;
    }

    // Devuelve true si el mensaje ya se puede borrar de la cola.
    // false = dejarlo, para que la cola lo vuelva a entregar.
    public boolean procesar(long id) {
        if (!dao.tomar(id)) {
            // Solo se borra si ya no hay nada que hacer: inexistente, anulada o generada.
            // En cualquier otro caso está ocupada en ese momento: se deja para reintentar.
            String estado = dao.estado(id);
            return estado == null || estado.equals("ANU") || estado.equals("GEN");
        }

        String paso = "generar el detalle"; // para que soporte sepa dónde falló
        try {
            dao.generarDetalle(id);

            paso = "guardar el archivo";
            almacen.guardar(dao.empresa(id), id, armarCsv(dao.lineas(id)));

            // Si en un intento anterior el correo ya salió, no se repite.
            paso = "enviar el correo";
            if (!dao.correoEnviado(id)) {
                correo.avisar(id, dao.destinatarios(id));
                dao.marcarCorreoEnviado(id);
            }

            dao.terminar(id, "GEN", "Reporte generado");
            log.info("Solicitud {} generada", id);
            return true;
        } catch (RuntimeException error) {
            // En el log solo el tipo de error: sin datos de pacientes.
            log.error("Solicitud {} falló al {}: {}", id, paso, error.getClass().getSimpleName());
            dao.terminar(id, "ERR", "No se pudo " + paso);
            return false; // la cola reintenta; tras 3 intentos va a la cola de errores
        }
    }

    // CSV separado por punto y coma, que Excel abre directamente.
    private String armarCsv(List<LineaReporte> lineas) {
        StringBuilder csv = new StringBuilder("orden;convenio;fecha;paciente;valor\n");
        for (LineaReporte linea : lineas) {
            csv.append(linea.ordenId()).append(';')
                    .append(texto(linea.convenio())).append(';')
                    .append(linea.fechaOrden()).append(';')
                    .append(texto(linea.paciente())).append(';')
                    .append(linea.valor()).append('\n');
        }
        return csv.toString();
    }

    // Entre comillas, y sin permitir que Excel lo tome como una fórmula.
    private String texto(String valor) {
        if (valor.startsWith("=") || valor.startsWith("+") || valor.startsWith("-") || valor.startsWith("@")) {
            valor = "'" + valor;
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
