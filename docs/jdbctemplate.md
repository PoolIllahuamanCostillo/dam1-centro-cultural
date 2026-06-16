# Guía rápida de JdbcTemplate

## Consultar una lista

```java
String sql = "SELECT id, nombre FROM espacios ORDER BY nombre";
return jdbcTemplate.query(sql, (rs, rowNum) -> {
    Espacio espacio = new Espacio();
    espacio.setId(rs.getLong("id"));
    espacio.setNombre(rs.getString("nombre"));
    return espacio;
});
```

## Consultar un elemento

```java
String sql = "SELECT id, nombre FROM actividades WHERE id = ?";
return jdbcTemplate.queryForObject(sql, rowMapper, id);
```

## Insertar

```java
String sql = "INSERT INTO ejemplo (nombre, fecha) VALUES (?, ?)";
jdbcTemplate.update(sql, objeto.getNombre(), objeto.getFecha());
```

## Actualizar

```java
String sql = "UPDATE reservas SET estado = ? WHERE id = ?";
jdbcTemplate.update(sql, estado, id);
```

## Fechas y horas

```java
LocalDate fecha = rs.getDate("fecha").toLocalDate();
LocalTime hora = rs.getTime("hora_inicio").toLocalTime();
```

## Relaciones

Puedes usar `JOIN` y crear los objetos relacionados dentro del `RowMapper`. Usa alias para evitar nombres repetidos:

```sql
SELECT r.id,
       e.id AS espacio_id,
       e.nombre AS espacio_nombre
FROM reservas r
JOIN espacios e ON e.id = r.espacio_id
```
