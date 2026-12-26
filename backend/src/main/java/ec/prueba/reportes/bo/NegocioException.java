package ec.prueba.reportes.bo;

import org.springframework.http.HttpStatus;

// Error de negocio: lleva un código, un mensaje claro y el estado HTTP.
public class NegocioException extends RuntimeException {

    private final String codigo;
    private final HttpStatus estado;

    public NegocioException(HttpStatus estado, String codigo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
