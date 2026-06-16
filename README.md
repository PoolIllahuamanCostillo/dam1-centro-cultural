# Examen de Programación — DAM1

## Gestión de reservas de un centro cultural

- **Duración:** 2 horas y 30 minutos
- **Tecnologías:** Spring Boot, Thymeleaf, Maven, MySQL y JDBC o JPA
- **Entrega:** proyecto completo según indique el profesor

---

## 1. Objetivo

Debes completar una aplicación web para gestionar las reservas de espacios de un centro cultural municipal.

El centro organiza actividades de cine, música, lectura, exposiciones y talleres. Cada actividad puede solicitar la reserva de uno de los espacios disponibles para una fecha y una franja horaria determinada.

El proyecto base contiene:

- la configuración inicial de Spring Boot;
- la conexión con MySQL mediante Docker Compose;
- las tablas y datos de prueba;
- las páginas HTML ya diseñadas;
- documentación de ayuda en `docs`.

Tu trabajo consiste en implementar la parte Java de la aplicación y conectar las vistas proporcionadas con los datos reales.

La aplicación debe seguir una arquitectura por capas:

```text
controller
service
repository
model
```

Puedes añadir paquetes como `dto`, `mapper` o `exception` si consideras que aportan claridad, pero no son obligatorios.

---

## 2. Puesta en marcha

Levanta la base de datos:

```bash
docker compose up -d
```

Datos de conexión:

```text
Servidor: localhost
Puerto: 3308
Base de datos: examen_cultural
Usuario: dam1
Contraseña: dam1
```

Para reiniciar completamente los datos:

```bash
docker compose down -v
docker compose up -d
```

---

## 3. Base de datos

Debes analizar el script `mysql/init/01-schema-data.sql`.

La aplicación trabaja con tres conceptos principales:

### Espacios

Representan las salas que se pueden reservar. Cada espacio tiene nombre, ubicación, aforo, tipo y disponibilidad.

### Actividades

Representan las actividades organizadas por el centro. Cada actividad tiene nombre, responsable, correo de contacto y categoría.

### Reservas

Relacionan una actividad con un espacio para una fecha y una franja horaria. Además, guardan el número previsto de asistentes, el estado y unas observaciones opcionales.

La aplicación tendrá como máximo **tres entidades principales**.

No es necesario crear entidades para los estados, los tipos de espacio o las categorías. Puedes representarlos mediante `String` o `enum`.

---

## 4. Requisitos técnicos

La aplicación debe:

- usar Spring Boot y Thymeleaf;
- acceder a la base de datos MySQL proporcionada;
- utilizar JDBC o JPA;
- separar controlador, servicio y repositorio;
- evitar el acceso directo a la base de datos desde los controladores;
- evitar listas en memoria como sustituto de MySQL;
- respetar la estructura de tablas proporcionada;
- usar las páginas HTML incluidas como base visual.

En caso de usar JPA, Hibernate no puede crear ni modificar las tablas. No se permite:

```properties
spring.jpa.hibernate.ddl-auto=create
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.hibernate.ddl-auto=update
```

---

## 5. Funcionalidades

### 5.1. Agenda de reservas

Implementa una pantalla principal con las reservas existentes.

Ruta recomendada:

```text
GET /reservas
```

Cada reserva debe mostrar, como mínimo:

- fecha y horario;
- título;
- espacio reservado;
- actividad;
- asistentes previstos;
- estado.

La información debe proceder de MySQL e incluir los datos relacionados de espacio y actividad.

La agenda debe aparecer ordenada por fecha y hora de inicio.

---

### 5.2. Filtros

La pantalla principal debe permitir filtrar las reservas.

Debes implementar correctamente, como mínimo, uno de estos filtros:

- estado de la reserva;
- fecha concreta.

Se valorará mejor que puedan combinarse ambos filtros.

Ejemplos:

- mostrar solo reservas `PENDIENTE`;
- mostrar las reservas del `2026-06-20`;
- mostrar las reservas `CONFIRMADA` de una fecha concreta.

---

### 5.3. Detalle de una reserva

Implementa una pantalla de detalle.

Ruta recomendada:

```text
GET /reservas/{id}
```

Debe mostrar toda la información de la reserva, incluyendo:

- datos de fecha y horario;
- asistentes previstos;
- observaciones;
- datos del espacio;
- datos de la actividad y de su responsable.

Si el identificador no existe, debe mostrarse un error controlado o redirigirse de forma segura.

---

### 5.4. Crear una reserva

Implementa un formulario para registrar una nueva reserva.

Rutas recomendadas:

```text
GET /reservas/nueva
POST /reservas
```

El formulario debe permitir seleccionar:

- una actividad existente;
- un espacio existente y disponible.

También debe solicitar:

- título;
- fecha;
- hora de inicio;
- hora de finalización;
- asistentes previstos;
- observaciones opcionales.

Toda reserva nueva debe guardarse inicialmente con estado `PENDIENTE`, aunque el formulario no envíe ese valor.

Al guardar correctamente, debe persistirse en MySQL y volver a la agenda.

---

### 5.5. Validaciones

No deben guardarse reservas incorrectas.

Como mínimo, valida que:

- el título no esté vacío;
- la fecha exista;
- las horas de inicio y finalización existan;
- la hora de finalización sea posterior a la hora de inicio;
- el número de asistentes sea mayor que cero;
- se haya seleccionado una actividad;
- se haya seleccionado un espacio;
- el número de asistentes no supere el aforo del espacio.

Las validaciones pueden realizarse mediante anotaciones, en el servicio o combinando ambas opciones.

Si existen errores, la aplicación debe impedir el guardado y permitir corregir los datos.

---

### 5.6. Confirmar una reserva

Desde la agenda o el detalle debe poder confirmarse una reserva pendiente.

Ruta recomendada:

```text
POST /reservas/{id}/confirmar
```

Al confirmar, el estado debe cambiar de `PENDIENTE` a `CONFIRMADA`.

No se puede confirmar una reserva cuando exista otra reserva `CONFIRMADA` para el mismo espacio, la misma fecha y un horario que se solape.

Dos horarios se solapan cuando se cumple:

```text
nuevoInicio < reservaExistente.horaFin
y
nuevoFin > reservaExistente.horaInicio
```

Ejemplos:

- 17:00–19:00 se solapa con 18:30–20:00.
- 17:00–19:00 no se solapa con 19:00–21:00.
- Las reservas de espacios diferentes no generan conflicto.

Si existe conflicto, no debe modificarse el estado y debe mostrarse un mensaje comprensible.

Una reserva ya confirmada o cancelada no debe volver a confirmarse.

---

### 5.7. Cancelar una reserva

Desde la agenda o el detalle debe poder cancelarse una reserva.

Ruta recomendada:

```text
POST /reservas/{id}/cancelar
```

Al cancelar, el estado debe cambiar a `CANCELADA`.

No debes eliminar registros de la base de datos.

---

## 6. Páginas proporcionadas

Se incluyen estas vistas:

```text
reservas-agenda.html
reserva-detalle.html
reserva-formulario.html
error.html
```

El diseño visual ya está realizado. Debes adaptarlas o completar su integración con Thymeleaf para:

- recorrer colecciones;
- mostrar valores reales;
- crear enlaces dinámicos;
- enviar formularios;
- cargar los `select` de espacios y actividades;
- mostrar errores y mensajes cuando corresponda.

No se valora diseñar páginas nuevas ni cambiar el aspecto visual.

---

## 7. Requisitos mínimos de funcionamiento

Para considerar la aplicación funcional debe:

- compilar y arrancar;
- conectarse a MySQL;
- cargar `/reservas`;
- mostrar reservas reales de la base de datos;
- permitir crear una nueva reserva;
- separar controlador, servicio y repositorio.

Un proyecto que no compile o no arranque tendrá una valoración muy limitada.

Un proyecto que sustituya la base de datos por listas en memoria no será una solución válida.

---