package ec.prueba.reportes.dao;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import ec.prueba.reportes.dto.EstadoDTO;

// DAO: lee la tabla catálogo de estados de solicitud.
@Repository
public class EstadoDAO {

    private final JdbcClient jdbc;

    public EstadoDAO(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<EstadoDTO> listar() {
        return jdbc.sql("select codigo, nombre from estado_solicitud order by nombre")
                .query(EstadoDTO.class)
                .list();
    }
}
