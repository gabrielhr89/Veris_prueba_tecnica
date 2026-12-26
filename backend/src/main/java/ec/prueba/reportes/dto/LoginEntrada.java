package ec.prueba.reportes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Lo que envía el front al ingresar. Las anotaciones validan cada campo.
public record LoginEntrada(
        @NotBlank @Size(max = 60) String usuario,
        @NotBlank @Size(max = 72) String clave) {
}
