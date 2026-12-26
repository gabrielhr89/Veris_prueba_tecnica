package ec.prueba.reportes.dao;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import ec.prueba.reportes.modelo.Usuario;

// DAO: aquí vive el SQL de la tabla usuario.
@Repository
public class UsuarioDAO {

    // La conexión a la base, configurada en application.yml.
    private final JdbcClient jdbc;

    public UsuarioDAO(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // Devuelve el usuario activo con ese nombre, o null si no existe.
    public Usuario buscar(String username) {
        // :username es un parámetro: el valor nunca se pega dentro del SQL.
        String sql = """
                select username, clave_hash, empresa_id
                from usuario
                where username = :username
                  and es_activo = 'S'
                """;

        List<Usuario> encontrados = jdbc.sql(sql)
                .param("username", username)
                .query(Usuario.class)
                .list();

        if (encontrados.isEmpty()) {
            return null;
        }
        return encontrados.get(0);
    }
}
