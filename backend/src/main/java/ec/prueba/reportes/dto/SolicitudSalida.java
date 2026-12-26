package ec.prueba.reportes.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

// Una fila de la tabla. Los nombres son los que ya usa el front.
public record SolicitudSalida(
        long id,
        int convenioId,
        String convenioNombre,
        LocalDate fechaDesde,
        LocalDate fechaHasta,
        List<String> destinatarios,
        String estado,
        String estadoNombre,
        String motivoAnulacion,
        OffsetDateTime creadoEn,
        String creadoPor) {
}
