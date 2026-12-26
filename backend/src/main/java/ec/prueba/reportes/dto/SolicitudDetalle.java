package ec.prueba.reportes.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

// La solicitud más su historial. @JsonUnwrapped pone sus campos en el mismo nivel del JSON.
public record SolicitudDetalle(
        @JsonUnwrapped SolicitudSalida solicitud,
        List<HistorialSalida> historial) {
}
