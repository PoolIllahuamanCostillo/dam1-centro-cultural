# Consultas SQL de apoyo

Estas consultas son ejemplos. Adáptalas a la solución que hayas diseñado.

## Reservas con relaciones

```sql
SELECT r.*, e.nombre AS espacio_nombre, e.ubicacion, e.aforo,
       a.nombre AS actividad_nombre, a.responsable, a.email_contacto
FROM reservas r
JOIN espacios e ON e.id = r.espacio_id
JOIN actividades a ON a.id = r.actividad_id
ORDER BY r.fecha, r.hora_inicio;
```

## Espacios disponibles

```sql
SELECT * FROM espacios WHERE disponible = TRUE ORDER BY nombre;
```

## Cambiar estado

```sql
UPDATE reservas SET estado = ? WHERE id = ?;
```

## Buscar posibles conflictos

```sql
SELECT COUNT(*)
FROM reservas
WHERE espacio_id = ?
  AND fecha = ?
  AND estado = 'CONFIRMADA'
  AND id <> ?
  AND hora_inicio < ?
  AND hora_fin > ?;
```

El orden de los parámetros depende de cómo escribas el método. Analiza qué hora debe compararse con cada columna.
