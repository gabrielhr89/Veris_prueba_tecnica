package ec.prueba.reportes.api;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ec.prueba.reportes.bo.NegocioException;

// Convierte los errores en {codigo, mensaje}, sin trazas ni SQL.
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<Map<String, String>> negocio(NegocioException error) {
        return ResponseEntity.status(error.getEstado())
                .body(Map.of("codigo", error.getCodigo(), "mensaje", error.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(MethodArgumentNotValidException error) {
        return ResponseEntity.badRequest()
                .body(Map.of("codigo", "DATOS", "mensaje", "Revise los datos enviados."));
    }
}
