package com.fplumara.dam1.cultural.repository.impl;

import com.fplumara.dam1.cultural.model.Espacio;
import com.fplumara.dam1.cultural.model.TipoEspacio;
import com.fplumara.dam1.cultural.repository.EspacioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class EspacioRepositoryImpl implements EspacioRepository {

    private final JdbcTemplate jdbcTemplate;

    // Métodos auxiliar conocido como RowMapper: Mapea una fila de la BD a un objeto Espacio
    private Espacio mapEspacio(ResultSet rs) throws SQLException {
        // Instancia de objetos: Es la creación de un contenedor vacío en el que rellenas los
        // que traes d ela BD.
        Espacio espacio = new Espacio();

        // Se saca toda la info de las filas de la BD y se mete al objeto Espacio
        espacio.setId(rs.getLong("id"));
        espacio.setNombre(rs.getString("nombre"));
        espacio.setUbicacion(rs.getString("ubicacion"));
        espacio.setAforo(rs.getInt("aforo"));
        espacio.setTipo(TipoEspacio.valueOf(rs.getString("tipo")));
        espacio.setDisponible(rs.getBoolean("disponible"));

        return espacio; // Devolvemos el objeto ya lleno y listo para ser usado
    }



    @Override
    public List<Espacio> findDisponible() {
        String sql = """
        SELECT id, nombre, ubicacion, aforo, tipo, disponible
        FROM espacios
        WHERE disponible = TRUE
        ORDER BY nombre
        """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapEspacio(rs));
    }

    @Override
    public Optional<Espacio> findById(Long id) {
        String sql = """
                SELECT id, nombre, ubicacion, aforo, tipo, disponible
                FROM espacios
                WHERE id = ?
                """;

        return jdbcTemplate.query(sql, (rs,rowNum) -> mapEspacio(rs), id)
                .stream()
                .findFirst();
    }
}
