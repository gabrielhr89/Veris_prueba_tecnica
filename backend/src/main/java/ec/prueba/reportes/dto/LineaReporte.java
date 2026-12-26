package ec.prueba.reportes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// Una línea del reporte.
public record LineaReporte(long ordenId, String convenio, LocalDate fechaOrden, String paciente, BigDecimal valor) {
}
