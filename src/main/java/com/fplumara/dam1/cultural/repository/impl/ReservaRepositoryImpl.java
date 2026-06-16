package com.fplumara.dam1.cultural.repository.impl;

import com.fplumara.dam1.cultural.model.*;
import com.fplumara.dam1.cultural.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Repository
@RequiredArgsConstructor
public class ReservaRepositoryImpl implements ReservaRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String SELECT_COMPLETO = """
            SELECT
                r.id AS reserva_id,
                r.titulo,
                r.fecha,
                r.hora_inicio,
                r.hora_fin,
                r.asistentes_previstos,
                r.estado,
                r.observaciones,
                e.id AS espacio_id,
                e.nombre AS espacio_nombre,
                e.ubicacion AS espacio_ubicacion,
                e.aforo AS espacio_aforo,
                e.tipo AS espacio_tipo,
                e.disponible AS espacio_disponible,
                a.id AS actividad_id,
                a.nombre AS actividad_nombre,
                a.responsable AS actividad_responsable,
                a.email_contacto AS actividad_email,
                a.categoria AS actividad_categoria
            FROM reservas r
            JOIN espacios e ON e.id = r.espacio_id
            JOIN actividades a ON a.id = r.actividad_id
            """;

    private Reserva mapReserva(ResultSet rs, int rowNum) throws SQLException {
        Espacio espacio = new Espacio();
        espacio.setId(rs.getLong("espacio_id"));
        espacio.setNombre(rs.getString("espacio_nombre"));
        espacio.setUbicacion(rs.getString("espacio_ubicacion"));
        espacio.setAforo(rs.getInt("espacio_aforo"));
        espacio.setTipo(TipoEspacio.valueOf(rs.getString("espacio_tipo")));
        espacio.setDisponible(rs.getBoolean("espacio_disponible"));

        Actividad actividad = new Actividad();
        actividad.setId(rs.getLong("actividad_id"));
        actividad.setNombre(rs.getString("actividad_nombre"));
        actividad.setResponsable(rs.getString("actividad_responsable"));
        actividad.setEmailContacto(rs.getString("actividad_email"));
        actividad.setCategoria(CategoriaActividad.valueOf(rs.getString("actividad_categoria")));

        Reserva reserva = new Reserva();
        reserva.setId(rs.getLong("reserva_id"));
        reserva.setTitulo(rs.getString("titulo"));
        reserva.setFecha(rs.getDate("fecha").toLocalDate());
        reserva.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
        reserva.setHoraFin(rs.getTime("hora_fin").toLocalTime());
        reserva.setAsistentesPrevistos(rs.getInt("asistentes_previstos"));
        reserva.setEstado(EstadoReserva.valueOf(rs.getString("estado")));
        reserva.setObservaciones(rs.getString("observaciones"));
        reserva.setEspacio(espacio);
        reserva.setActividad(actividad);
        return reserva;
    }

    @Override
    public List<Reserva> findAll(String estado, LocalDate fecha) {
        StringBuilder sql = new StringBuilder(SELECT_COMPLETO);
        List<Object> parametros = new ArrayList<>();
        List<String> condiciones = new ArrayList<>();

        if (estado != null && !estado.isBlank()) {
            condiciones.add("r.estado = ?");
            parametros.add(estado);
        }

        if (fecha != null) {
            condiciones.add("r.fecha = ?");
            parametros.add(Date.valueOf(fecha));
        }

        if (!condiciones.isEmpty()) {
            sql.append(" WHERE ");
            sql.append(String.join(" AND ", condiciones));
        }

        sql.append(" ORDER BY r.fecha, r.hora_inicio");

        return jdbcTemplate.query(
                sql.toString(),
                this::mapReserva,
                parametros.toArray()
        );
    }


    @Override
    public Optional<Reserva> findById(Long id) {
        String sql = SELECT_COMPLETO + "WHERE r.id = ?";

        return jdbcTemplate.query(sql, this::mapReserva, id)
                .stream()
                .findFirst();
    }

    @Override
    public int save(Reserva reserva) {
        String sql = """
                INSERT INTO reservas (
                    titulo,
                    fecha,
                    hora_inicio,
                    hora_fin,
                    asistentes_previstos,
                    estado,
                    observaciones,
                    espacio_id,
                    actividad_id
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        return jdbcTemplate.update(
                sql,
                reserva.getTitulo(),
                Date.valueOf(reserva.getFecha()),
                Time.valueOf(reserva.getHoraInicio()),
                Time.valueOf(reserva.getHoraFin()),
                reserva.getAsistentesPrevistos(),
                reserva.getEstado().name(),
                reserva.getObservaciones(),
                reserva.getEspacio().getId(),
                reserva.getActividad().getId()
        );
    }

    @Override
    public int updateEstado(Long id, String estado) {
        String sql = "UPDATE reservas SET estado = ? WHERE id = ?";

        return jdbcTemplate.update(sql, estado, id);
    }


    @Override
    public boolean existeSolapamiento(
            Long reservaId,
            Long espacioId,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin
    ) {
        String sql = """
                SELECT COUNT(*)
                FROM reservas
                WHERE espacio_id = ?
                  AND fecha = ?
                  AND estado = 'CONFIRMADA'
                  AND id <> ?
                  AND ? < hora_fin
                  AND ? > hora_inicio
                """;

        Integer cantidad = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                espacioId,
                Date.valueOf(fecha),
                reservaId,
                Time.valueOf(horaInicio),
                Time.valueOf(horaFin)
        );

        return cantidad != null && cantidad > 0;
    }

}
