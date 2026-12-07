-- Esquema del historial de ejecuciones (H2).
-- Ajusta los nombres de tabla y columnas a los que use tu código JDBC.

CREATE TABLE IF NOT EXISTS ejecuciones (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_hora         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    archivo            VARCHAR(500)  NOT NULL,
    tamano_bytes       BIGINT        NOT NULL,
    plugin             VARCHAR(200)  NOT NULL,
    motivo             VARCHAR(500),
    palabras           INT           NOT NULL,
    lineas             INT           NOT NULL,
    palabra_frecuente  VARCHAR(200)
);
