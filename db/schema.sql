-- Esquema del historial de ejecuciones (H2). Es el mismo que crea RegistroJdbc al iniciar.

CREATE TABLE IF NOT EXISTS ejecuciones (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_hora         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    archivo            VARCHAR(500)  NOT NULL,
    tamano_bytes       BIGINT        NOT NULL,   -- métrica 1
    plugin             VARCHAR(200)  NOT NULL,
    motivo             VARCHAR(500),
    palabras           INT           NOT NULL,
    lineas             INT           NOT NULL,
    palabra_frecuente  VARCHAR(200),
    latencia_ms        BIGINT        DEFAULT 0 NOT NULL   -- métrica 2
);

-- Bases creadas con la versión anterior (sin latencia_ms): la columna se agrega sola.
ALTER TABLE ejecuciones ADD COLUMN IF NOT EXISTS latencia_ms BIGINT DEFAULT 0 NOT NULL;
