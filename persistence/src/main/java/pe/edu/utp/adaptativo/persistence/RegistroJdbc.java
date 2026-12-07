package pe.edu.utp.adaptativo.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import pe.edu.utp.adaptativo.core.Ejecucion;
import pe.edu.utp.adaptativo.core.RegistroEjecuciones;
import pe.edu.utp.adaptativo.core.RegistroException;

/**
 * Historial de ejecuciones guardado con JDBC en una base H2.
 *
 * <p>Usa consultas preparadas (sin concatenar texto en el SQL). La tabla se crea sola
 * si no existe; es la misma que describe {@code db/schema.sql}.</p>
 */
public class RegistroJdbc implements RegistroEjecuciones {

    private static final String CREAR_TABLA = """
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
            )""";

    private static final String INSERTAR = """
            INSERT INTO ejecuciones
                (fecha_hora, archivo, tamano_bytes, plugin, motivo, palabras, lineas, palabra_frecuente)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)""";

    private static final String LISTAR = """
            SELECT id, fecha_hora, archivo, tamano_bytes, plugin, motivo, palabras, lineas, palabra_frecuente
            FROM ejecuciones ORDER BY id""";

    private final ConfiguracionBd configuracion;

    /**
     * Abre el historial y crea la tabla si hace falta.
     *
     * @param configuracion datos de conexión
     * @throws RegistroException si no se puede conectar
     */
    public RegistroJdbc(ConfiguracionBd configuracion) {
        this.configuracion = Objects.requireNonNull(configuracion, "configuracion");
        try (Connection conexion = conectar(); Statement sentencia = conexion.createStatement()) {
            sentencia.execute(CREAR_TABLA);
        } catch (SQLException e) {
            throw new RegistroException("No se pudo preparar la base de datos", e);
        }
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                configuracion.url(), configuracion.usuario(), configuracion.clave());
    }

    @Override
    public void guardar(Ejecucion ejecucion) {
        Objects.requireNonNull(ejecucion, "ejecucion");
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(INSERTAR)) {
            sentencia.setTimestamp(1, Timestamp.valueOf(ejecucion.fechaHora()));
            sentencia.setString(2, ejecucion.archivo());
            sentencia.setLong(3, ejecucion.tamanoBytes());
            sentencia.setString(4, ejecucion.plugin());
            sentencia.setString(5, ejecucion.motivo());
            sentencia.setLong(6, ejecucion.palabras());
            sentencia.setLong(7, ejecucion.lineas());
            sentencia.setString(8, ejecucion.palabraFrecuente());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new RegistroException("No se pudo guardar la ejecución", e);
        }
    }

    @Override
    public List<Ejecucion> listar() {
        List<Ejecucion> ejecuciones = new ArrayList<>();
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                ejecuciones.add(new Ejecucion(
                        filas.getLong("id"),
                        filas.getTimestamp("fecha_hora").toLocalDateTime(),
                        filas.getString("archivo"),
                        filas.getLong("tamano_bytes"),
                        filas.getString("plugin"),
                        filas.getString("motivo"),
                        filas.getLong("palabras"),
                        filas.getLong("lineas"),
                        filas.getString("palabra_frecuente")));
            }
        } catch (SQLException e) {
            throw new RegistroException("No se pudo leer el historial", e);
        }
        return ejecuciones;
    }
}
