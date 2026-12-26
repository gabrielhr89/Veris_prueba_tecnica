package ec.prueba.reportes.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import ec.prueba.reportes.dto.LineaReporte;

// DAO del trabajador: usa el procedimiento y la función que están en la base.
@Repository
public class GeneracionDAO {

    private final JdbcClient jdbc;

    public GeneracionDAO(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // true si este proceso se quedó con la solicitud.
    public boolean tomar(long id) {
        return jdbc.sql("select tomar_solicitud(:id, 'trabajador')")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    // Estado y empresa de la solicitud, o null si no existe.
    public String estado(long id) {
        List<String> estados = jdbc.sql("select estado from solicitud_reporte where id = :id")
                .param("id", id)
                .query(String.class)
                .list();
        return estados.isEmpty() ? null : estados.get(0);
    }

    public int empresa(long id) {
        return jdbc.sql("select empresa_id from solicitud_reporte where id = :id")
                .param("id", id)
                .query(Integer.class)
                .single();
    }

    public boolean correoEnviado(long id) {
        return jdbc.sql("select correo_enviado_en is not null from solicitud_reporte where id = :id")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    public String[] destinatarios(long id) {
        return jdbc.sql("select destinatarios from solicitud_reporte where id = :id")
                .param("id", id)
                .query((fila, numero) -> (String[]) fila.getArray("destinatarios").getArray())
                .single();
    }

    public void marcarCorreoEnviado(long id) {
        jdbc.sql("update solicitud_reporte set correo_enviado_en = now() where id = :id")
                .param("id", id)
                .update();
    }

    public List<Long> crearMensuales(LocalDate desde, LocalDate hasta) {
        return jdbc.sql("select crear_solicitudes_mensuales(:desde, :hasta)")
                .param("desde", desde)
                .param("hasta", hasta)
                .query(Long.class)
                .list();
    }

    public void generarDetalle(long id) {
        jdbc.sql("call generar_detalle(:id)")
                .param("id", id)
                .update();
    }

    public List<LineaReporte> lineas(long id) {
        String sql = """
                select d.orden_id, c.nombre, d.fecha_orden, d.paciente, d.valor
                from solicitud_detalle d
                join convenio c on c.id = d.convenio_id
                where d.solicitud_id = :id
                order by c.nombre, d.fecha_orden, d.orden_id
                """;

        return jdbc.sql(sql)
                .param("id", id)
                .query((fila, numero) -> new LineaReporte(
                        fila.getLong("orden_id"),
                        fila.getString("nombre"),
                        fila.getObject("fecha_orden", LocalDate.class),
                        fila.getString("paciente"),
                        fila.getBigDecimal("valor")))
                .list();
    }

    // Cambia de PRO al estado final y deja el historial, todo en una sola sentencia.
    public void terminar(long id, String estadoFinal, String observacion) {
        String sql = """
                with cambiada as (
                  update solicitud_reporte
                  set estado = :estado, actualizado_por = 'trabajador', actualizado_en = now()
                  where id = :id and estado = 'PRO'
                  returning id
                )
                insert into solicitud_historial (solicitud_id, estado_anterior, estado_nuevo, usuario, observacion)
                select id, 'PRO', :estado, 'trabajador', :observacion from cambiada
                """;

        jdbc.sql(sql)
                .param("id", id)
                .param("estado", estadoFinal)
                .param("observacion", observacion)
                .update();
    }
}
