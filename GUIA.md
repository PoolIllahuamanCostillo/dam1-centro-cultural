# Guía paso a paso de resolución
## Examen DAM1 — Gestión de reservas de un centro cultural

Esta guía propone una solución con **Spring Boot, Thymeleaf, MySQL y `JdbcTemplate`**. No es la única solución válida, pero respeta el enunciado, la estructura de la base de datos y los nombres que esperan las plantillas HTML.

---

## 1. Leer primero el proyecto antes de programar

Antes de crear clases, hay que revisar tres elementos:

1. `README.md`: indica las funcionalidades y las rutas recomendadas.
2. `mysql/init/01-schema-data.sql`: muestra los nombres reales de las tablas, columnas y claves foráneas.
3. Las plantillas de `src/main/resources/templates`: muestran los atributos que los controladores deben enviar al modelo.

Las vistas esperan estos datos:

| Vista | Atributos necesarios |
|---|---|
| `reservas-agenda.html` | `reservas`, `estado`, `fecha` y opcionalmente `mensaje` |
| `reserva-detalle.html` | `reserva` |
| `reserva-formulario.html` | `reserva`, `actividades`, `espacios` y opcionalmente `errorGeneral` |
| `error.html` | `mensaje` |

La plantilla del formulario utiliza `actividadId` y `espacioId`. Como esos campos no pertenecen directamente a la tabla `reservas`, es razonable crear un DTO para recibir el formulario.

---

## 2. Arrancar primero la base de datos

Desde la carpeta del proyecto:

```bash
docker compose up -d
```

Comprobar que el contenedor está activo:

```bash
docker compose ps
```

Si hay que reiniciar completamente los datos:

```bash
docker compose down -v
docker compose up -d
```

La aplicación ya tiene configurada la conexión en `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3308/examen_cultural?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Madrid
spring.datasource.username=dam1
spring.datasource.password=dam1
```

Antes de continuar, ejecutar la aplicación y comprobar que arranca. Todavía fallará al acceder a `/reservas`, porque no existe ningún controlador, pero Spring Boot debe iniciarse correctamente.

---

## 3. Crear las clases del modelo

Se necesitan tres modelos: `Espacio`, `Actividad` y `Reserva`.

### 3.1. `Espacio`

```java
package com.fplumara.dam1.cultural.model;

public class Espacio {

    private Long id;
    private String nombre;
    private String ubicacion;
    private Integer aforo;
    private String tipo;
    private Boolean disponible;

    public Espacio() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Integer getAforo() {
        return aforo;
    }

    public void setAforo(Integer aforo) {
        this.aforo = aforo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }
}
```

### 3.2. `Actividad`

```java
package com.fplumara.dam1.cultural.model;

public class Actividad {

    private Long id;
    private String nombre;
    private String responsable;
    private String emailContacto;
    private String categoria;

    public Actividad() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public String getEmailContacto() {
        return emailContacto;
    }

    public void setEmailContacto(String emailContacto) {
        this.emailContacto = emailContacto;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
```

### 3.3. `Reserva`

```java
package com.fplumara.dam1.cultural.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reserva {

    private Long id;
    private String titulo;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer asistentesPrevistos;
    private String estado;
    private String observaciones;
    private Espacio espacio;
    private Actividad actividad;

    public Reserva() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public Integer getAsistentesPrevistos() {
        return asistentesPrevistos;
    }

    public void setAsistentesPrevistos(Integer asistentesPrevistos) {
        this.asistentesPrevistos = asistentesPrevistos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Espacio getEspacio() {
        return espacio;
    }

    public void setEspacio(Espacio espacio) {
        this.espacio = espacio;
    }

    public Actividad getActividad() {
        return actividad;
    }

    public void setActividad(Actividad actividad) {
        this.actividad = actividad;
    }
}
```

Se podría usar un `enum` para el estado, pero no es obligatorio. Para una prueba de 2 horas y 30 minutos, utilizar `String` es una solución válida si se controlan correctamente los valores.

---

## 4. Crear un DTO para el formulario

La vista `reserva-formulario.html` contiene estos campos:

```html
th:field="*{actividadId}"
th:field="*{espacioId}"
```

La entidad `Reserva` contiene objetos `Actividad` y `Espacio`, no identificadores sueltos. Un DTO evita añadir campos artificiales al modelo.

```java
package com.fplumara.dam1.cultural.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaForm {

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    @NotNull(message = "Debes seleccionar una fecha")
    private LocalDate fecha;

    @NotNull(message = "Debes indicar la hora de inicio")
    private LocalTime horaInicio;

    @NotNull(message = "Debes indicar la hora de finalización")
    private LocalTime horaFin;

    @NotNull(message = "Debes indicar el número de asistentes")
    @Positive(message = "El número de asistentes debe ser mayor que cero")
    private Integer asistentesPrevistos;

    private String observaciones;

    @NotNull(message = "Debes seleccionar un espacio")
    private Long espacioId;

    @NotNull(message = "Debes seleccionar una actividad")
    private Long actividadId;

    public ReservaForm() {
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public Integer getAsistentesPrevistos() {
        return asistentesPrevistos;
    }

    public void setAsistentesPrevistos(Integer asistentesPrevistos) {
        this.asistentesPrevistos = asistentesPrevistos;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Long getEspacioId() {
        return espacioId;
    }

    public void setEspacioId(Long espacioId) {
        this.espacioId = espacioId;
    }

    public Long getActividadId() {
        return actividadId;
    }

    public void setActividadId(Long actividadId) {
        this.actividadId = actividadId;
    }
}
```

No hace falta crear un mapper independiente. La conversión del DTO a `Reserva` puede realizarse en el servicio porque es pequeña y clara.

---

## 5. Crear los repositorios sencillos

### 5.1. Repositorio de espacios

```java
package com.fplumara.dam1.cultural.repository;

import com.fplumara.dam1.cultural.model.Espacio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EspacioRepository {

    private final JdbcTemplate jdbcTemplate;

    public EspacioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Espacio> findDisponibles() {
        String sql = """
                SELECT id, nombre, ubicacion, aforo, tipo, disponible
                FROM espacios
                WHERE disponible = true
                ORDER BY nombre
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapEspacio(rs));
    }

    public Optional<Espacio> findById(Long id) {
        String sql = """
                SELECT id, nombre, ubicacion, aforo, tipo, disponible
                FROM espacios
                WHERE id = ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapEspacio(rs), id)
                .stream()
                .findFirst();
    }

    private Espacio mapEspacio(java.sql.ResultSet rs) throws java.sql.SQLException {
        Espacio espacio = new Espacio();
        espacio.setId(rs.getLong("id"));
        espacio.setNombre(rs.getString("nombre"));
        espacio.setUbicacion(rs.getString("ubicacion"));
        espacio.setAforo(rs.getInt("aforo"));
        espacio.setTipo(rs.getString("tipo"));
        espacio.setDisponible(rs.getBoolean("disponible"));
        return espacio;
    }
}
```

### 5.2. Repositorio de actividades

```java
package com.fplumara.dam1.cultural.repository;

import com.fplumara.dam1.cultural.model.Actividad;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ActividadRepository {

    private final JdbcTemplate jdbcTemplate;

    public ActividadRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Actividad> findAll() {
        String sql = """
                SELECT id, nombre, responsable, email_contacto, categoria
                FROM actividades
                ORDER BY nombre
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapActividad(rs));
    }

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

    private Actividad mapActividad(java.sql.ResultSet rs) throws java.sql.SQLException {
        Actividad actividad = new Actividad();
        actividad.setId(rs.getLong("id"));
        actividad.setNombre(rs.getString("nombre"));
        actividad.setResponsable(rs.getString("responsable"));
        actividad.setEmailContacto(rs.getString("email_contacto"));
        actividad.setCategoria(rs.getString("categoria"));
        return actividad;
    }
}
```

---

## 6. Crear el repositorio de reservas

Este repositorio concentra las consultas SQL de reservas.

### 6.1. Consulta base con relaciones

Para que las vistas puedan utilizar expresiones como:

```html
${reserva.espacio.nombre}
${reserva.actividad.responsable}
```

la consulta debe recuperar también los datos de `espacios` y `actividades` mediante `JOIN`.

```java
package com.fplumara.dam1.cultural.repository;

import com.fplumara.dam1.cultural.model.Actividad;
import com.fplumara.dam1.cultural.model.Espacio;
import com.fplumara.dam1.cultural.model.Reserva;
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
public class ReservaRepository {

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

    private final JdbcTemplate jdbcTemplate;

    public ReservaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
```

### 6.2. Listado con filtros combinables

```java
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
```

Esta forma permite:

- no aplicar filtros;
- filtrar solo por estado;
- filtrar solo por fecha;
- combinar estado y fecha.

### 6.3. Buscar una reserva por identificador

```java
    public Optional<Reserva> findById(Long id) {
        String sql = SELECT_COMPLETO + " WHERE r.id = ?";

        return jdbcTemplate.query(sql, this::mapReserva, id)
                .stream()
                .findFirst();
    }
```

### 6.4. Insertar una reserva

```java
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
                reserva.getEstado(),
                reserva.getObservaciones(),
                reserva.getEspacio().getId(),
                reserva.getActividad().getId()
        );
    }
```

### 6.5. Cambiar el estado

```java
    public int updateEstado(Long id, String estado) {
        String sql = "UPDATE reservas SET estado = ? WHERE id = ?";
        return jdbcTemplate.update(sql, estado, id);
    }
```

### 6.6. Comprobar solapamientos

La condición del enunciado es:

```text
nuevoInicio < horaFinExistente
nuevoFin > horaInicioExistente
```

La consulta SQL puede comprobarlo directamente:

```java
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
```

El `id <> ?` evita que, en otros contextos, una reserva se detecte a sí misma como conflicto.

### 6.7. Mapear el resultado completo

```java
    private Reserva mapReserva(ResultSet rs, int rowNum) throws SQLException {
        Espacio espacio = new Espacio();
        espacio.setId(rs.getLong("espacio_id"));
        espacio.setNombre(rs.getString("espacio_nombre"));
        espacio.setUbicacion(rs.getString("espacio_ubicacion"));
        espacio.setAforo(rs.getInt("espacio_aforo"));
        espacio.setTipo(rs.getString("espacio_tipo"));
        espacio.setDisponible(rs.getBoolean("espacio_disponible"));

        Actividad actividad = new Actividad();
        actividad.setId(rs.getLong("actividad_id"));
        actividad.setNombre(rs.getString("actividad_nombre"));
        actividad.setResponsable(rs.getString("actividad_responsable"));
        actividad.setEmailContacto(rs.getString("actividad_email"));
        actividad.setCategoria(rs.getString("actividad_categoria"));

        Reserva reserva = new Reserva();
        reserva.setId(rs.getLong("reserva_id"));
        reserva.setTitulo(rs.getString("titulo"));
        reserva.setFecha(rs.getDate("fecha").toLocalDate());
        reserva.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
        reserva.setHoraFin(rs.getTime("hora_fin").toLocalTime());
        reserva.setAsistentesPrevistos(rs.getInt("asistentes_previstos"));
        reserva.setEstado(rs.getString("estado"));
        reserva.setObservaciones(rs.getString("observaciones"));
        reserva.setEspacio(espacio);
        reserva.setActividad(actividad);
        return reserva;
    }
}
```

En este momento ya se puede probar el acceso a datos mediante el servicio y el controlador del listado.

---


## 7. Crear excepciones propias

La aplicación puede producir distintos errores:

- se intenta consultar una reserva que no existe;
- se selecciona un espacio o una actividad inexistente;
- la hora de finalización no es posterior a la hora de inicio;
- el número de asistentes supera el aforo;
- se intenta confirmar una reserva que se solapa con otra;
- se intenta realizar un cambio de estado no permitido.

No es recomendable utilizar `IllegalArgumentException` para representar todos estos casos. Es preferible crear excepciones propias que indiquen claramente qué ha ocurrido.

Crear el paquete:

```text
exception
```

La estructura será:

```text
exception
├── RecursoNoEncontradoException.java
├── ReglaNegocioException.java
├── ConflictoReservaException.java
└── GlobalExceptionHandler.java
```

### 7.1. `RecursoNoEncontradoException`

Se utilizará cuando no exista una reserva, un espacio o una actividad.

```java
package com.fplumara.dam1.cultural.exception;

public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
```

### 7.2. `ReglaNegocioException`

Se utilizará cuando una operación incumpla una regla de la aplicación.

```java
package com.fplumara.dam1.cultural.exception;

public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
```

### 7.3. `ConflictoReservaException`

El solapamiento es una de las reglas principales del examen, por lo que resulta razonable representarlo mediante una excepción específica.

```java
package com.fplumara.dam1.cultural.exception;

public class ConflictoReservaException extends ReglaNegocioException {

    public ConflictoReservaException(String mensaje) {
        super(mensaje);
    }
}
```

La jerarquía queda así:

```text
RuntimeException
└── ReglaNegocioException
    └── ConflictoReservaException
```

No es necesario crear una excepción diferente para cada pequeño error. Lo importante es evitar utilizar excepciones genéricas para todos los casos y mantener una estructura coherente.

---

## 8. Crear el servicio

La lógica de negocio no debe estar en el controlador ni en el repositorio.

```java
package com.fplumara.dam1.cultural.service;

import com.fplumara.dam1.cultural.dto.ReservaForm;
import com.fplumara.dam1.cultural.exception.RecursoNoEncontradoException;
import com.fplumara.dam1.cultural.model.Actividad;
import com.fplumara.dam1.cultural.model.Espacio;
import com.fplumara.dam1.cultural.model.Reserva;
import com.fplumara.dam1.cultural.repository.ActividadRepository;
import com.fplumara.dam1.cultural.repository.EspacioRepository;
import com.fplumara.dam1.cultural.repository.ReservaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final EspacioRepository espacioRepository;
    private final ActividadRepository actividadRepository;

    public ReservaService(
            ReservaRepository reservaRepository,
            EspacioRepository espacioRepository,
            ActividadRepository actividadRepository
    ) {
        this.reservaRepository = reservaRepository;
        this.espacioRepository = espacioRepository;
        this.actividadRepository = actividadRepository;
    }

    public List<Reserva> listar(String estado, LocalDate fecha) {
        return reservaRepository.findAll(estado, fecha);
    }

    public Reserva buscarPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La reserva indicada no existe"));
    }

    public List<Espacio> listarEspaciosDisponibles() {
        return espacioRepository.findDisponibles();
    }

    public List<Actividad> listarActividades() {
        return actividadRepository.findAll();
    }
```

### 9.1. Crear una reserva

```java
    public void crear(ReservaForm form) {
        if (form.getHoraInicio() == null || form.getHoraFin() == null) {
            throw new ReglaNegocioException("Debes indicar las dos horas");
        }

        if (!form.getHoraFin().isAfter(form.getHoraInicio())) {
            throw new ReglaNegocioException(
                    "La hora de finalización debe ser posterior a la de inicio"
            );
        }

        Espacio espacio = espacioRepository.findById(form.getEspacioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("El espacio seleccionado no existe"));

        if (!Boolean.TRUE.equals(espacio.getDisponible())) {
            throw new ReglaNegocioException("El espacio seleccionado no está disponible");
        }

        if (form.getAsistentesPrevistos() > espacio.getAforo()) {
            throw new ReglaNegocioException(
                    "El número de asistentes supera el aforo del espacio"
            );
        }

        Actividad actividad = actividadRepository.findById(form.getActividadId())
                .orElseThrow(() -> new RecursoNoEncontradoException("La actividad seleccionada no existe"));

        Reserva reserva = new Reserva();
        reserva.setTitulo(form.getTitulo().trim());
        reserva.setFecha(form.getFecha());
        reserva.setHoraInicio(form.getHoraInicio());
        reserva.setHoraFin(form.getHoraFin());
        reserva.setAsistentesPrevistos(form.getAsistentesPrevistos());
        reserva.setObservaciones(form.getObservaciones());
        reserva.setEstado("PENDIENTE");
        reserva.setEspacio(espacio);
        reserva.setActividad(actividad);

        reservaRepository.save(reserva);
    }
```

El estado se asigna en el servidor. No se debe confiar en que el formulario envíe `PENDIENTE`.

### 9.2. Confirmar una reserva

```java
    public void confirmar(Long id) {
        Reserva reserva = buscarPorId(id);

        if (!"PENDIENTE".equals(reserva.getEstado())) {
            throw new ReglaNegocioException(
                    "Solo se pueden confirmar reservas pendientes"
            );
        }

        boolean hayConflicto = reservaRepository.existeSolapamiento(
                reserva.getId(),
                reserva.getEspacio().getId(),
                reserva.getFecha(),
                reserva.getHoraInicio(),
                reserva.getHoraFin()
        );

        if (hayConflicto) {
            throw new ConflictoReservaException(
                    "No se puede confirmar: existe otra reserva confirmada " +
                    "para el mismo espacio y horario"
            );
        }

        reservaRepository.updateEstado(id, "CONFIRMADA");
    }
```

### 9.3. Cancelar una reserva

```java
    public void cancelar(Long id) {
        Reserva reserva = buscarPorId(id);

        if ("CANCELADA".equals(reserva.getEstado())) {
            throw new ReglaNegocioException("La reserva ya está cancelada");
        }

        reservaRepository.updateEstado(id, "CANCELADA");
    }
}
```

---


## 9. Crear un manejador global de excepciones

Para evitar repetir bloques `try/catch` en todos los métodos del controlador, se puede utilizar `@ControllerAdvice`.

```java
package com.fplumara.dam1.cultural.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public String manejarRecursoNoEncontrado(
            RecursoNoEncontradoException exception,
            Model model
    ) {
        model.addAttribute("mensaje", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(ConflictoReservaException.class)
    public String manejarConflictoReserva(
            ConflictoReservaException exception,
            Model model
    ) {
        model.addAttribute("mensaje", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public String manejarReglaNegocio(
            ReglaNegocioException exception,
            Model model
    ) {
        model.addAttribute("mensaje", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String manejarErrorGeneral(
            Exception exception,
            Model model
    ) {
        model.addAttribute(
                "mensaje",
                "Se ha producido un error inesperado"
        );
        return "error";
    }
}
```

El último método actúa como tratamiento general para errores no contemplados. No conviene mostrar directamente al usuario el mensaje de cualquier `Exception`, porque podría contener información técnica sobre la aplicación o la base de datos.

---

## 10. Crear el controlador

El controlador se limita a:

- recibir peticiones;
- llamar al servicio;
- enviar datos a las vistas;
- decidir redirecciones.

```java
package com.fplumara.dam1.cultural.controller;

import com.fplumara.dam1.cultural.exception.ReglaNegocioException;
import com.fplumara.dam1.cultural.dto.ReservaForm;
import com.fplumara.dam1.cultural.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }
```

### 10.1. Listado y filtros

```java
    @GetMapping
    public String listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            Model model
    ) {
        model.addAttribute("reservas", reservaService.listar(estado, fecha));
        model.addAttribute("estado", estado);
        model.addAttribute("fecha", fecha);
        return "reservas-agenda";
    }
```

Es importante devolver al modelo `estado` y `fecha`, porque la vista los utiliza para conservar los filtros seleccionados.

### 10.2. Detalle

```java
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("reserva", reservaService.buscarPorId(id));
        return "reserva-detalle";
    }
```

### 10.3. Mostrar el formulario

```java
    @GetMapping("/nueva")
    public String mostrarFormulario(Model model) {
        model.addAttribute("reserva", new ReservaForm());
        cargarOpciones(model);
        return "reserva-formulario";
    }
```

El atributo debe llamarse exactamente `reserva`, porque la plantilla contiene:

```html
th:object="${reserva}"
```

### 10.4. Procesar el formulario

```java
    @PostMapping
    public String crear(
            @Valid ReservaForm reserva,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            cargarOpciones(model);
            return "reserva-formulario";
        }

        try {
            reservaService.crear(reserva);
            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Reserva creada correctamente"
            );
            return "redirect:/reservas";
        } catch (ReglaNegocioException exception) {
            model.addAttribute("errorGeneral", exception.getMessage());
            cargarOpciones(model);
            return "reserva-formulario";
        }
    }
```

Cuando el formulario tiene errores hay que volver a cargar `actividades` y `espacios`. Si no se hace, los desplegables aparecerán vacíos o la plantilla dará error.

### 10.5. Confirmar

```java
    @PostMapping("/{id}/confirmar")
    public String confirmar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        reservaService.confirmar(id);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "Reserva confirmada correctamente"
        );

        return "redirect:/reservas";
    }
```

### 10.6. Cancelar

```java
    @PostMapping("/{id}/cancelar")
    public String cancelar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        reservaService.cancelar(id);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "Reserva cancelada correctamente"
        );

        return "redirect:/reservas";
    }

    private void cargarOpciones(Model model) {
        model.addAttribute("actividades", reservaService.listarActividades());
        model.addAttribute("espacios", reservaService.listarEspaciosDisponibles());
    }
}
```

---

## 11. Mejorar los errores de validación del formulario

La plantilla solo muestra directamente el error del campo `titulo`. Para que los alumnos vean también los errores de los demás campos, convendría añadir debajo de cada entrada un `span` equivalente.

Ejemplo para `fecha`:

```html
<input id="fecha" type="date" th:field="*{fecha}">
<span class="error"
      th:if="${#fields.hasErrors('fecha')}"
      th:errors="*{fecha}">
    Error en la fecha
</span>
```

Ejemplo para `espacioId`:

```html
<select id="espacioId" th:field="*{espacioId}">
    ...
</select>
<span class="error"
      th:if="${#fields.hasErrors('espacioId')}"
      th:errors="*{espacioId}">
    Error en el espacio
</span>
```

No es imprescindible rediseñar las vistas, pero sí completar la integración con Thymeleaf cuando haga falta.

---

## 12. Orden recomendado durante el examen

### Fase 1 — 15 minutos

1. Leer el README.
2. Revisar el SQL.
3. Revisar qué atributos esperan las plantillas.
4. Arrancar Docker y Spring Boot.

### Fase 2 — 25 minutos

1. Crear los tres modelos.
2. Crear el DTO del formulario.
3. Crear `EspacioRepository` y `ActividadRepository`.

### Fase 3 — 35 minutos

1. Crear `ReservaRepository`.
2. Implementar la consulta con `JOIN`.
3. Implementar listado, filtros y detalle.
4. Probar `/reservas` y `/reservas/{id}`.

En este punto ya deberían estar cubiertos el funcionamiento básico, la persistencia, gran parte de la agenda y el detalle.

### Fase 4 — 35 minutos

1. Mostrar el formulario.
2. Cargar actividades y espacios disponibles.
3. Validar campos básicos.
4. Guardar una reserva con estado `PENDIENTE`.
5. Comprobar en MySQL o en la agenda que se ha guardado.

### Fase 5 — 25 minutos

1. Implementar `updateEstado`.
2. Implementar cancelación.
3. Implementar confirmación.
4. Añadir la consulta de solapamiento.
5. Probar un caso con conflicto y otro sin conflicto.

### Fase 6 — 15 minutos

1. Probar todos los enlaces y formularios.
2. Comprobar errores de identificadores inexistentes.
3. Revisar que no hay acceso a datos desde el controlador.
4. Revisar nombres de atributos de Thymeleaf.
5. Completar la explicación final del README.

---

## 13. Pruebas manuales mínimas

### Listado

- Abrir `/reservas`.
- Deben aparecer los ocho registros iniciales.
- Deben estar ordenados por fecha y hora.

### Filtros

- Filtrar por `PENDIENTE`.
- Filtrar por `2026-06-20`.
- Combinar `CONFIRMADA` y `2026-06-20`.

### Detalle

- Abrir una reserva existente.
- Probar una ruta inexistente, por ejemplo `/reservas/9999`.

### Creación

- Crear una reserva válida.
- Comprobar que aparece como `PENDIENTE`.
- Intentar guardar con hora fin anterior a hora inicio.
- Intentar superar el aforo.
- Intentar enviar título vacío.

### Confirmación

La base de datos incluye una reserva confirmada en el Auditorio Aurora el 18 de junio, de 18:00 a 20:00.

Para probar el solapamiento, se puede crear otra reserva pendiente:

- mismo espacio;
- fecha `2026-06-18`;
- horario `19:00–21:00`.

Al confirmarla, la aplicación debe impedirlo.

También debe permitir una reserva del mismo espacio:

- fecha `2026-06-18`;
- horario `20:00–21:00`.

No existe solapamiento porque una termina exactamente cuando empieza la otra.

### Cancelación

- Cancelar una reserva pendiente.
- Cancelar una reserva confirmada.
- Comprobar que el registro sigue existiendo y que su estado es `CANCELADA`.

---

## 14. Errores frecuentes

### Utilizar listas en memoria

No es válido sustituir MySQL por un `ArrayList`. Todos los datos deben proceder de la base de datos.

### Devolver solo los identificadores relacionados

Las vistas necesitan objetos completos:

```java
reserva.getEspacio().getNombre();
reserva.getActividad().getResponsable();
```

Por eso la consulta de reservas debe utilizar `JOIN` y construir los objetos relacionados.

### No recargar los desplegables cuando hay errores

Al regresar al formulario por una validación fallida deben volver a añadirse:

```java
model.addAttribute("actividades", ...);
model.addAttribute("espacios", ...);
```

### Guardar el estado recibido desde el formulario

El estado inicial debe establecerse en el servidor:

```java
reserva.setEstado("PENDIENTE");
```

### Poner la regla de solapamiento en el controlador

La comprobación pertenece al servicio. El repositorio solo ejecuta la consulta SQL.

### Considerar conflicto cuando las franjas solo se tocan

`17:00–19:00` y `19:00–21:00` no se solapan. Por eso deben usarse comparaciones estrictas `<` y `>`, no `<=` ni `>=`.

### Confirmar cualquier estado

Solo se puede confirmar una reserva `PENDIENTE`.

### Eliminar en lugar de cancelar

Cancelar significa ejecutar un `UPDATE`, nunca un `DELETE`.

---

## 15. Qué partes son imprescindibles y cuáles mejoran la nota

### Imprescindible para considerar la aplicación funcional

- Arranca y conecta con MySQL.
- Muestra reservas reales.
- Tiene capas separadas.
- Permite crear una reserva.

### Para una nota media o alta

- Detalle completo con relaciones.
- Filtros funcionales.
- Validaciones de horario y aforo.
- Cancelación sin borrado.

### Para completar la máxima dificultad del examen

- Filtros combinables.
- Confirmación solo desde `PENDIENTE`.
- Detección correcta de solapamientos.
- Mensajes de error comprensibles.
- Código limpio con responsabilidades bien repartidas.

---

## 16. Estructura final esperada

```text
src/main/java/com/fplumara/dam1/cultural
├── controller
│   └── ReservaController.java
├── dto
│   └── ReservaForm.java
├── exception
│   ├── ConflictoReservaException.java
│   ├── GlobalExceptionHandler.java
│   ├── RecursoNoEncontradoException.java
│   └── ReglaNegocioException.java
├── model
│   ├── Actividad.java
│   ├── Espacio.java
│   └── Reserva.java
├── repository
│   ├── ActividadRepository.java
│   ├── EspacioRepository.java
│   └── ReservaRepository.java
├── service
│   └── ReservaService.java
└── ExamenDam1Application.java
```

Esta solución no necesita un mapper independiente. El DTO resulta útil porque el formulario trabaja con `actividadId` y `espacioId`, mientras que el modelo de dominio trabaja con objetos `Actividad` y `Espacio`.
