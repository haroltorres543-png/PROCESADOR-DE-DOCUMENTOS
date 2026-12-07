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
import java.util.Optional;

import pe.edu.utp.adaptativo.core.Ejecucion;
import pe.edu.utp.adaptativo.core.RegistroEjecuciones;
import pe.edu.utp.adaptativo.core.RegistroException;

/**
 * Historial de ejecuciones guardado con JDBC en una base H2: CRUD completo.
 *
 * <p>Usa consultas preparadas (sin concatenar texto en el SQL). La tabla se crea sola
 * si no existe; es la misma que describe {@code db/schema.sql}. Si la base se creó con una
 * versión anterior (sin la columna {@code latencia_ms}), la columna se agrega sola.</p>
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
                palabra_frecuente  VARCHAR(200),
                latencia_ms        BIGINT        DEFAULT 0 NOT NULL
            )""";

    private static final String AGREGAR_LATENCIA =
            "ALTER TABLE ejecuciones ADD COLUMN IF NOT EXISTS latencia_ms BIGINT DEFAULT 0 NOT NULL";

    private static final String COLUMNAS =
            "id, fecha_hora, archivo, tamano_bytes, plugin, motivo, palabras, lineas, "
                    + "palabra_frecuente, latencia_ms";

    private static final String INSERTAR = """
            INSERT INTO ejecuciones
                (fecha_hora, archivo, tamano_bytes, plugin, motivo, palabras, lineas,
                 palabra_frecuente, latencia_ms)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""";

    private static final String LISTAR = "SELECT " + COLUMNAS + " FROM ejecuciones ORDER BY id";

    private static final String BUSCAR = "SELECT " + COLUMNAS + " FROM ejecuciones WHERE id = ?";

    private static final String ACTUALIZAR = """
            UPDATE ejecuciones
            SET fecha_hora = ?, archivo = ?, tamano_bytes = ?, plugin = ?, motivo = ?,
                palabras = ?, lineas = ?, palabra_frecuente = ?, latencia_ms = ?
            WHERE id = ?""";

    private static final String ELIMINAR = "DELETE FROM ejecuciones WHERE id = ?";

    private static final String ELIMINAR_TODO = "DELETE FROM ejecuciones";

    private final ConfiguracionBd configuracion;

    /**
     * Abre el historial y prepara la tabla si hace falta.
     *
     * @param configuracion datos de conexión
     * @throws RegistroException si no se puede conectar
     */
    public RegistroJdbc(ConfiguracionBd configuracion) {
        this.configuracion = Objects.requireNonNull(configuracion, "configuracion");
        try (Connection conexion = conectar(); Statement sentencia = conexion.createStatement()) {
            sentencia.execute(CREAR_TABLA);
            sentencia.execute(AGREGAR_LATENCIA);
        } catch (SQLException e) {
            throw new RegistroException("No se pudo preparar la base de datos", e);
        }
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                configuracion.url(), configuracion.usuario(), configuracion.clave());
    }

    @Override
    public long guardar(Ejecucion ejecucion) {
        Objects.requireNonNull(ejecucion, "ejecucion");
        try (Connection conexion = conectar();
             PreparedStatement sentencia =
                     conexion.prepareStatement(INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarDatos(sentencia, ejecucion);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getLong(1);
                }
            }
            throw new RegistroException("La base de datos no devolvió el id del registro nuevo", null);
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
                ejecuciones.add(leerFila(filas));
            }
        } catch (SQLException e) {
            throw new RegistroException("No se pudo leer el historial", e);
        }
        return ejecuciones;
    }

    @Override
    public Optional<Ejecucion> buscar(long id) {
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(BUSCAR)) {
            sentencia.setLong(1, id);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next() ? Optional.of(leerFila(filas)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RegistroException("No se pudo buscar la ejecución " + id, e);
        }
    }

    @Override
    public boolean actualizar(Ejecucion ejecucion) {
        Objects.requireNonNull(ejecucion, "ejecucion");
        if (ejecucion.id() == null) {
            throw new IllegalArgumentException("Para actualizar, la ejecución debe tener id");
        }
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(ACTUALIZAR)) {
            asignarDatos(sentencia, ejecucion);
            sentencia.setLong(10, ejecucion.id());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RegistroException("No se pudo actualizar la ejecución " + ejecucion.id(), e);
        }
    }

    @Override
    public boolean eliminar(long id) {
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(ELIMINAR)) {
            sentencia.setLong(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RegistroException("No se pudo eliminar la ejecución " + id, e);
        }
    }

    @Override
    public int eliminarTodo() {
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(ELIMINAR_TODO)) {
            return sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new RegistroException("No se pudo vaciar el historial", e);
        }
    }

    /** Parámetros 1 a 9, comunes al INSERT y al UPDATE. */
    private static void asignarDatos(PreparedStatement sentencia, Ejecucion e) throws SQLException {
        sentencia.setTimestamp(1, Timestamp.valueOf(e.fechaHora()));
        sentencia.setString(2, e.archivo());
        sentencia.setLong(3, e.tamanoBytes());
        sentencia.setString(4, e.plugin());
        sentencia.setString(5, e.motivo());
        sentencia.setLong(6, e.palabras());
        sentencia.setLong(7, e.lineas());
        sentencia.setString(8, e.palabraFrecuente());
        sentencia.setLong(9, e.latenciaMs());
    }

    private static Ejecucion leerFila(ResultSet filas) throws SQLException {
        return new Ejecucion(
                filas.getLong("id"),
                filas.getTimestamp("fecha_hora").toLocalDateTime(),
                filas.getString("archivo"),
                filas.getLong("tamano_bytes"),
                filas.getString("plugin"),
                filas.getString("motivo"),
                filas.getLong("palabras"),
                filas.getLong("lineas"),
                filas.getString("palabra_frecuente"),
                filas.getLong("latencia_ms"));
    }
}
