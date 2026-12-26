package ec.prueba.reportes.dto;

// Lo que se responde al ingresar.
public record LoginRespuesta(String token, long expiraEnSegundos) {
}
