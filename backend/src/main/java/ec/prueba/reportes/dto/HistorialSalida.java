package ec.prueba.reportes.dto;

import java.time.OffsetDateTime;

// Un cambio de estado de la solicitud.
public record HistorialSalida(
        String estadoAnterior,
        String estadoNuevo,
        String estadoNombre,
        String usuario,
        OffsetDateTime fecha,
        String observacion) {
}
