package ec.prueba.reportes.dto;

import java.util.List;

// Una página de resultados y el total de registros.
public record Pagina(List<SolicitudSalida> items, long total) {
}
