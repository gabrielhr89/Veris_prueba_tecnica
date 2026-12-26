package ec.prueba.reportes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// El motivo es obligatorio para anular.
public record AnulacionEntrada(@NotBlank @Size(max = 200) String motivo) {
}
