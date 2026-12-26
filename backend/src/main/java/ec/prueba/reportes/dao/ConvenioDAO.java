package ec.prueba.reportes.dao;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import ec.prueba.reportes.dto.ConvenioDTO;

// DAO: el SQL.
@Repository
public class ConvenioDAO {

    private final JdbcClient jdbc;

    public ConvenioDAO(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // Solo los convenios activos de la empresa indicada.
    public List<ConvenioDTO> listar(int empresaId) {
        String sql = """
                select id, nombre
                from convenio
                where empresa_id = :empresaId
                  and es_activo = 'S'
                order by nombre
                """;

        return jdbc.sql(sql)
                .param("empresaId", empresaId)
                .query(ConvenioDTO.class)
                .list();
    }
}
