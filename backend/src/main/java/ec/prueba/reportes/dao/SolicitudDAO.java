package ec.prueba.reportes.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import ec.prueba.reportes.dto.HistorialSalida;
import ec.prueba.reportes.dto.SolicitudEntrada;
import ec.prueba.reportes.dto.SolicitudSalida;

// DAO: el SQL de las solicitudes. Todo va con parámetros, nada concatenado.
@Repository
public class SolicitudDAO {

    // Un filtro que llega vacío (null) no filtra. La empresa se filtra siempre.
    private static final String FILTROS = """
            where s.empresa_id = :empresaId
              and (cast(:estado as varchar) is null or s.estado = :estado)
              and (cast(:convenioId as int) is null or s.convenio_id = :convenioId)
              and (cast(:fechaDesde as date) is null or cast(s.creado_en as date) >= :fechaDesde)
              and (cast(:fechaHasta as date) is null or cast(s.creado_en as date) <= :fechaHasta)
            """;

    private final JdbcClient jdbc;

    public SolicitudDAO(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<SolicitudSalida> listar(int empresaId, String estado, Integer convenioId,
            LocalDate fechaDesde, LocalDate fechaHasta, int tamanio, long saltar) {
        String sql = """
                select s.id, s.convenio_id, c.nombre as convenio_nombre, s.fecha_desde, s.fecha_hasta,
                       s.destinatarios, s.estado, e.nombre as estado_nombre, s.motivo_anulacion, s.creado_en, s.creado_por
                from solicitud_reporte s
                left join convenio c on c.id = s.convenio_id
                join estado_solicitud e on e.codigo = s.estado
                """ + FILTROS + """
                order by s.id desc
                limit :tamanio offset :saltar
                """;

        return jdbc.sql(sql)
                .param("empresaId", empresaId)
                .param("estado", estado)
                .param("convenioId", convenioId)
                .param("fechaDesde", fechaDesde)
                .param("fechaHasta", fechaHasta)
                .param("tamanio", tamanio)
                .param("saltar", saltar)
                .query((fila, numero) -> aSolicitud(fila))
                .list();
    }

    // Total con los mismos filtros, para la paginación.
    public long contar(int empresaId, String estado, Integer convenioId,
            LocalDate fechaDesde, LocalDate fechaHasta) {
        String sql = "select count(*) from solicitud_reporte s " + FILTROS;

        return jdbc.sql(sql)
                .param("empresaId", empresaId)
                .param("estado", estado)
                .param("convenioId", convenioId)
                .param("fechaDesde", fechaDesde)
                .param("fechaHasta", fechaHasta)
                .query(Long.class)
                .single();
    }

    // Inserta y devuelve el id generado.
    public long insertar(int empresaId, String usuario, SolicitudEntrada datos) {
        String sql = """
                insert into solicitud_reporte
                  (empresa_id, convenio_id, fecha_desde, fecha_hasta, destinatarios, creado_por)
                values
                  (:empresaId, :convenioId, :fechaDesde, :fechaHasta, cast(:destinatarios as text[]), :usuario)
                returning id
                """;

        return jdbc.sql(sql)
                .param("empresaId", empresaId)
                .param("convenioId", datos.convenioId())
                .param("fechaDesde", datos.fechaDesde())
                .param("fechaHasta", datos.fechaHasta())
                .param("destinatarios", datos.destinatarios().toArray(new String[0]))
                .param("usuario", usuario)
                .query(Long.class)
                .single();
    }

    // Devuelve null si no existe o si es de otra empresa.
    public SolicitudSalida buscar(int empresaId, long id) {
        String sql = """
                select s.id, s.convenio_id, c.nombre as convenio_nombre, s.fecha_desde, s.fecha_hasta,
                       s.destinatarios, s.estado, e.nombre as estado_nombre, s.motivo_anulacion, s.creado_en, s.creado_por
                from solicitud_reporte s
                left join convenio c on c.id = s.convenio_id
                join estado_solicitud e on e.codigo = s.estado
                where s.id = :id
                  and s.empresa_id = :empresaId
                """;

        List<SolicitudSalida> encontradas = jdbc.sql(sql)
                .param("id", id)
                .param("empresaId", empresaId)
                .query((fila, numero) -> aSolicitud(fila))
                .list();

        if (encontradas.isEmpty()) {
            return null;
        }
        return encontradas.get(0);
    }

    public List<HistorialSalida> historial(long solicitudId) {
        String sql = """
                select h.estado_anterior, h.estado_nuevo, e.nombre as estado_nombre,
                       h.usuario, h.fecha, h.observacion
                from solicitud_historial h
                join estado_solicitud e on e.codigo = h.estado_nuevo
                where h.solicitud_id = :solicitudId
                order by h.id
                """;

        return jdbc.sql(sql)
                .param("solicitudId", solicitudId)
                .query((fila, numero) -> new HistorialSalida(
                        fila.getString("estado_anterior"),
                        fila.getString("estado_nuevo"),
                        fila.getString("estado_nombre"),
                        fila.getString("usuario"),
                        fila.getObject("fecha", OffsetDateTime.class),
                        fila.getString("observacion")))
                .list();
    }

    // Devuelve cuántas filas cambió: 0 si el estado ya no es el que se leyó.
    // El archivo se puede descargar durante 7 días desde que se avisó.
    public boolean descargaVigente(long id) {
        return jdbc.sql("""
                select coalesce(correo_enviado_en > now() - interval '7 days', false)
                from solicitud_reporte
                where id = :id
                """)
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    public int editar(int empresaId, long id, String estadoActual, String usuario, SolicitudEntrada datos) {
        String sql = """
                update solicitud_reporte
                set convenio_id = :convenioId,
                    fecha_desde = :fechaDesde,
                    fecha_hasta = :fechaHasta,
                    destinatarios = cast(:destinatarios as text[]),
                    correo_enviado_en = null,
                    actualizado_por = :usuario,
                    actualizado_en = now()
                where id = :id
                  and empresa_id = :empresaId
                  and estado = :estadoActual
                """;

        return jdbc.sql(sql)
                .param("convenioId", datos.convenioId())
                .param("fechaDesde", datos.fechaDesde())
                .param("fechaHasta", datos.fechaHasta())
                .param("destinatarios", datos.destinatarios().toArray(new String[0]))
                .param("usuario", usuario)
                .param("id", id)
                .param("empresaId", empresaId)
                .param("estadoActual", estadoActual)
                .update();
    }

    // No se borra: cambia a ANU y guarda el motivo.
    public int anular(int empresaId, long id, String estadoActual, String usuario, String motivo) {
        String sql = """
                update solicitud_reporte
                set estado = 'ANU',
                    motivo_anulacion = :motivo,
                    actualizado_por = :usuario,
                    actualizado_en = now()
                where id = :id
                  and empresa_id = :empresaId
                  and estado = :estadoActual
                """;

        return jdbc.sql(sql)
                .param("motivo", motivo)
                .param("usuario", usuario)
                .param("id", id)
                .param("empresaId", empresaId)
                .param("estadoActual", estadoActual)
                .update();
    }

    // estadoAnterior va en null cuando la solicitud se acaba de crear.
    public void insertarHistorial(long solicitudId, String estadoAnterior, String estado, String usuario,
            String observacion) {
        String sql = """
                insert into solicitud_historial (solicitud_id, estado_anterior, estado_nuevo, usuario, observacion)
                values (:solicitudId, :estadoAnterior, :estado, :usuario, :observacion)
                """;

        jdbc.sql(sql)
                .param("solicitudId", solicitudId)
                .param("estadoAnterior", estadoAnterior)
                .param("estado", estado)
                .param("usuario", usuario)
                .param("observacion", observacion)
                .update();
    }

    // Convierte una fila de la base en el objeto que se responde.
    private SolicitudSalida aSolicitud(ResultSet fila) throws SQLException {
        String[] correos = (String[]) fila.getArray("destinatarios").getArray();

        return new SolicitudSalida(
                fila.getLong("id"),
                fila.getInt("convenio_id"),
                fila.getString("convenio_nombre"),
                fila.getObject("fecha_desde", LocalDate.class),
                fila.getObject("fecha_hasta", LocalDate.class),
                List.of(correos),
                fila.getString("estado"),
                fila.getString("estado_nombre"),
                fila.getString("motivo_anulacion"),
                fila.getObject("creado_en", OffsetDateTime.class),
                fila.getString("creado_por"));
    }
}
