SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

DROP TABLE IF EXISTS reservas;
DROP TABLE IF EXISTS actividades;
DROP TABLE IF EXISTS espacios;

CREATE TABLE espacios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    ubicacion VARCHAR(120) NOT NULL,
    aforo INT NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    disponible BOOLEAN NOT NULL
);

CREATE TABLE actividades (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    responsable VARCHAR(100) NOT NULL,
    email_contacto VARCHAR(150) NOT NULL,
    categoria VARCHAR(50) NOT NULL
);

CREATE TABLE reservas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    asistentes_previstos INT NOT NULL,
    estado VARCHAR(30) NOT NULL,
    observaciones VARCHAR(500),
    espacio_id BIGINT NOT NULL,
    actividad_id BIGINT NOT NULL,
    CONSTRAINT fk_reserva_espacio FOREIGN KEY (espacio_id) REFERENCES espacios(id),
    CONSTRAINT fk_reserva_actividad FOREIGN KEY (actividad_id) REFERENCES actividades(id)
);

INSERT INTO espacios (nombre, ubicacion, aforo, tipo, disponible) VALUES
('Auditorio Aurora', 'Planta baja', 180, 'AUDITORIO', TRUE),
('Sala Nube', 'Primera planta', 35, 'AULA', TRUE),
('Taller Norte', 'Patio interior', 24, 'TALLER', TRUE),
('Galería Central', 'Planta baja', 90, 'EXPOSICION', TRUE),
('Estudio Sonoro', 'Sótano', 12, 'ESTUDIO', FALSE);

INSERT INTO actividades (nombre, responsable, email_contacto, categoria) VALUES
('Cine de barrio', 'Lucía Gómez', 'lucia@centrocultural.es', 'CINE'),
('Laboratorio creativo', 'Álvaro Martín', 'alvaro@centrocultural.es', 'TALLER'),
('Club de lectura', 'Marta Sanz', 'marta@centrocultural.es', 'LECTURA'),
('Música abierta', 'Daniel Ortega', 'daniel@centrocultural.es', 'MUSICA'),
('Memoria del distrito', 'Sara León', 'sara@centrocultural.es', 'EXPOSICION');

INSERT INTO reservas (titulo, fecha, hora_inicio, hora_fin, asistentes_previstos, estado, observaciones, espacio_id, actividad_id) VALUES
('Proyección de cortometrajes locales', '2026-06-18', '18:00:00', '20:00:00', 120, 'CONFIRMADA', 'Se necesita probar el proyector una hora antes.', 1, 1),
('Iniciación a la serigrafía', '2026-06-19', '17:00:00', '19:30:00', 18, 'PENDIENTE', 'Material incluido.', 3, 2),
('Encuentro con autora invitada', '2026-06-20', '11:00:00', '12:30:00', 30, 'CONFIRMADA', NULL, 2, 3),
('Ensayo del grupo juvenil', '2026-06-20', '17:30:00', '19:30:00', 10, 'PENDIENTE', 'Necesitan cuatro micrófonos.', 5, 4),
('Montaje de exposición fotográfica', '2026-06-22', '09:00:00', '14:00:00', 12, 'CONFIRMADA', 'Acceso de furgoneta por puerta lateral.', 4, 5),
('Taller de collage familiar', '2026-06-23', '17:00:00', '18:30:00', 22, 'CANCELADA', 'Cancelada por falta de inscripciones.', 3, 2),
('Debate sobre cine documental', '2026-06-24', '19:00:00', '21:00:00', 80, 'PENDIENTE', NULL, 1, 1),
('Sesión mensual del club', '2026-06-25', '18:00:00', '19:30:00', 28, 'CONFIRMADA', 'Libro del mes: La mala costumbre.', 2, 3);
