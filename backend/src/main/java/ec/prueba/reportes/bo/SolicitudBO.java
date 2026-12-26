package ec.prueba.reportes.bo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ec.prueba.reportes.almacen.Almacen;
import ec.prueba.reportes.cola.Cola;
import ec.prueba.reportes.dao.ConvenioDAO;
import ec.prueba.reportes.dao.SolicitudDAO;
import ec.prueba.reportes.dto.ConvenioDTO;
import ec.prueba.reportes.dto.Pagina;
import ec.prueba.reportes.dto.SolicitudDetalle;
import ec.prueba.reportes.dto.SolicitudEntrada;
import ec.prueba.reportes.dto.SolicitudSalida;

// BO: las reglas de las solicitudes.
@Service
public class SolicitudBO {

    private final SolicitudDAO solicitudDAO;
    private final ConvenioDAO convenioDAO;

    private final Cola cola;

    private final Almacen almacen;

    public SolicitudBO(SolicitudDAO solicitudDAO, ConvenioDAO convenioDAO, Cola cola, Almacen almacen) {
        this.solicitudDAO = solicitudDAO;
        this.convenioDAO = convenioDAO;
        this.cola = cola;
        this.almacen = almacen;
    }

    public Pagina consultar(int empresaId, String estado, Integer convenioId,
            LocalDate fechaDesde, LocalDate fechaHasta, int pagina, int tamanio) {
        // Límites para que nadie pida páginas negativas ni enormes.
        int tamanioSeguro = Math.min(Math.max(tamanio, 1), 50);
        int paginaSegura = Math.max(pagina, 0);
        long saltar = (long) paginaSegura * tamanioSeguro;

        List<SolicitudSalida> items = solicitudDAO.listar(
                empresaId, estado, convenioId, fechaDesde, fechaHasta, tamanioSeguro, saltar);
        long total = solicitudDAO.contar(empresaId, estado, convenioId, fechaDesde, fechaHasta);

        return new Pagina(items, total);
    }

    // @Transactional: se guardan la solicitud y su historial, o ninguno.
    @Transactional
    public long crear(int empresaId, String usuario, SolicitudEntrada datos) {
        validarRango(datos.fechaDesde(), datos.fechaHasta());
        validarConvenio(empresaId, datos.convenioId());

        long id = solicitudDAO.insertar(empresaId, usuario, datos);
        solicitudDAO.insertarHistorial(id, null, "ING", usuario, "Creación");
        return id;
    }

    public SolicitudDetalle ver(int empresaId, long id) {
        SolicitudSalida solicitud = obtener(empresaId, id);
        return new SolicitudDetalle(solicitud, solicitudDAO.historial(id));
    }

    // Regla: solo se edita en ING o ERR.
    @Transactional
    public void editar(int empresaId, String usuario, long id, SolicitudEntrada datos) {
        String estado = obtener(empresaId, id).estado();
        if (!estado.equals("ING") && !estado.equals("ERR")) {
            throw new NegocioException(HttpStatus.CONFLICT, "ESTADO",
                    "Solo se puede editar en estado Ingresada o Error.");
        }
        validarRango(datos.fechaDesde(), datos.fechaHasta());
        validarConvenio(empresaId, datos.convenioId());

        confirmarCambio(solicitudDAO.editar(empresaId, id, estado, usuario, datos));
        solicitudDAO.insertarHistorial(id, estado, estado, usuario, "Edición");
    }

    // Regla: no se anula lo que ya está anulado ni lo que se está procesando.
    @Transactional
    public void anular(int empresaId, String usuario, long id, String motivo) {
        String estado = obtener(empresaId, id).estado();
        if (estado.equals("ANU") || estado.equals("PRO")) {
            throw new NegocioException(HttpStatus.CONFLICT, "ESTADO",
                    "No se puede anular en su estado actual.");
        }

        confirmarCambio(solicitudDAO.anular(empresaId, id, estado, usuario, motivo));
        solicitudDAO.insertarHistorial(id, estado, "ANU", usuario, motivo);
    }

    // Regla: solo se genera en ING o ERR. Aquí no se arma nada: solo se deja en la cola.
    // El estado cambia a PRO cuando el trabajador la tome.
    @Transactional
    public void generar(int empresaId, String usuario, long id) {
        String estado = obtener(empresaId, id).estado();
        if (!estado.equals("ING") && !estado.equals("ERR")) {
            throw new NegocioException(HttpStatus.CONFLICT, "ESTADO",
                    "Solo se puede generar en estado Ingresada o Error.");
        }

        solicitudDAO.insertarHistorial(id, estado, estado, usuario, "Enviada a generar");
        try {
            cola.enviar(id);
        } catch (RuntimeException error) {
            // Al lanzar la excepción, @Transactional deshace el historial.
            throw new NegocioException(HttpStatus.SERVICE_UNAVAILABLE, "COLA",
                    "No se pudo enviar a generar. Intente de nuevo.");
        }
    }

    // Regla: solo la empresa dueña, solo si está Generada y por tiempo limitado.
    public byte[] descargar(int empresaId, String usuario, long id) {
        if (!obtener(empresaId, id).estado().equals("GEN")) {
            throw new NegocioException(HttpStatus.CONFLICT, "ESTADO", "El reporte todavía no está generado.");
        }
        if (!solicitudDAO.descargaVigente(id)) {
            throw new NegocioException(HttpStatus.GONE, "CADUCADO", "El archivo ya no está disponible.");
        }

        solicitudDAO.insertarHistorial(id, "GEN", "GEN", usuario, "Descargó el archivo");
        return almacen.leer(empresaId, id);
    }

    // Si no es de la empresa, responde igual que si no existiera.
    private SolicitudSalida obtener(int empresaId, long id) {
        SolicitudSalida solicitud = solicitudDAO.buscar(empresaId, id);
        if (solicitud == null) {
            throw new NegocioException(HttpStatus.NOT_FOUND, "NO_EXISTE", "La solicitud no existe.");
        }
        return solicitud;
    }

    // Otro proceso cambió el estado entre la lectura y el cambio.
    private void confirmarCambio(int filas) {
        if (filas == 0) {
            throw new NegocioException(HttpStatus.CONFLICT, "ESTADO",
                    "La solicitud cambió. Vuelva a consultar.");
        }
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (hasta.isBefore(desde) || hasta.isAfter(desde.plusMonths(3))) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "RANGO",
                    "El rango de fechas debe ser válido y de máximo 3 meses.");
        }
    }

    // El convenio debe ser de la empresa del usuario.
    private void validarConvenio(int empresaId, int convenioId) {
        for (ConvenioDTO convenio : convenioDAO.listar(empresaId)) {
            if (convenio.id() == convenioId) {
                return;
            }
        }
        throw new NegocioException(HttpStatus.BAD_REQUEST, "CONVENIO", "El convenio no es válido.");
    }
}
