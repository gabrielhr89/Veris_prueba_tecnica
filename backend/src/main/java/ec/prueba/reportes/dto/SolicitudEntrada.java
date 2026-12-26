package ec.prueba.reportes.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Lo que envía el front al crear. La empresa y el usuario NO vienen aquí: salen del token.
public record SolicitudEntrada(
        @NotNull Integer convenioId,
        @NotNull LocalDate fechaDesde,
        @NotNull LocalDate fechaHasta,
        @NotEmpty List<@NotBlank @Email @Size(max = 120) String> destinatarios) {
}
