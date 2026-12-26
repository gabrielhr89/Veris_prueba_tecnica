package ec.prueba.reportes.modelo;

// Los datos de un usuario que se leen de la base. No se envía al front.
public record Usuario(String username, String claveHash, int empresaId) {
}
