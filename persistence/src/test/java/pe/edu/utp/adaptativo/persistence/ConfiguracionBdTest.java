package pe.edu.utp.adaptativo.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** La configuración sale del entorno o de .env, nunca del código. */
class ConfiguracionBdTest {

    @TempDir
    Path tmp;

    @Test
    void sinNadaUsaLosValoresPorDefecto() {
        ConfiguracionBd c = ConfiguracionBd.cargar(Map.of(), tmp.resolve("no-hay.env"));
        assertEquals("jdbc:h2:file:./data/historial", c.url());
        assertEquals("sa", c.usuario());
        assertEquals("", c.clave());
    }

    @Test
    void leeElArchivoEnvIgnorandoComentarios() throws IOException {
        Path env = Files.writeString(tmp.resolve(".env"),
                "# comentario\nDB_URL=jdbc:h2:mem:x\nDB_USER=admin\n\nDB_PASSWORD=secreta\n");
        ConfiguracionBd c = ConfiguracionBd.cargar(Map.of(), env);
        assertEquals("jdbc:h2:mem:x", c.url());
        assertEquals("admin", c.usuario());
        assertEquals("secreta", c.clave());
    }

    @Test
    void elEntornoTienePrioridadSobreElArchivo() throws IOException {
        Path env = Files.writeString(tmp.resolve(".env"), "DB_USER=archivo\n");
        ConfiguracionBd c = ConfiguracionBd.cargar(Map.of("DB_USER", "entorno"), env);
        assertEquals("entorno", c.usuario());
    }
}
