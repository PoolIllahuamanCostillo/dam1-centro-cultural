package com.fplumara.dam1.cultural.repository.impl;

import com.fplumara.dam1.cultural.model.Actividad;
import com.fplumara.dam1.cultural.model.CategoriaActividad;
import com.fplumara.dam1.cultural.repository.ActividadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;


@Repository
@RequiredArgsConstructor
public class ActividadRepositoryImpl implements ActividadRepository {

    private final JdbcTemplate jdbcTemplate;

    private Actividad mapActividad(ResultSet rs) throws SQLException {
        Actividad actividad = new Actividad();
        actividad.setId(rs.getLong("id"));
        actividad.setNombre(rs.getString("nombre"));
        actividad.setResponsable(rs.getString("responsable"));
        actividad.setEmailContacto(rs.getString("email_contacto"));
        actividad.setCategoria(CategoriaActividad.valueOf(rs.getString("categoria")));
        return actividad;
    }

    @Override
    public List<Actividad> findAll() {
        String sql = """
                SELECT id, nombre, responsable, email_contacto, categoria
                FROM actividades
                ORDER BY nombre
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapActividad(rs));
    }

    @Override
    public Optional<Actividad> findById(Long id) {
        String sql = """
                SELECT id, nombre, responsable, email_contacto, categoria
                FROM actividades
                WHERE id = ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapActividad(rs), id)
                .stream()
                .findFirst();
    }
}
