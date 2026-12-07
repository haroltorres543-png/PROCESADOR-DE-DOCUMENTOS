package pe.edu.utp.adaptativo.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Lector de JSON sencillo, sin librerías externas.
 *
 * <p>Convierte el texto en: {@code Map<String,Object>} (objeto), {@code List<Object>} (arreglo),
 * {@code String}, {@code Long} (enteros), {@code Double} (decimales), {@code Boolean} o {@code null}.</p>
 */
public final class MiniJson {

    private final String texto;
    private int pos;

    private MiniJson(String texto) {
        this.texto = texto;
    }

    /**
     * Lee un texto JSON completo.
     *
     * @param texto el JSON
     * @return el valor leído
     * @throws JsonInvalidoException si el texto está mal formado
     */
    public static Object parsear(String texto) {
        Objects.requireNonNull(texto, "texto");
        MiniJson lector = new MiniJson(texto);
        lector.saltarEspacios();
        Object valor = lector.valor();
        lector.saltarEspacios();
        if (lector.pos < texto.length()) {
            throw lector.error("Hay texto sobrante después del JSON");
        }
        return valor;
    }

    private Object valor() {
        char c = mirar();
        if (c == '{') {
            return objeto();
        }
        if (c == '[') {
            return lista();
        }
        if (c == '"') {
            return cadena();
        }
        if (c == 't') {
            return literal("true", Boolean.TRUE);
        }
        if (c == 'f') {
            return literal("false", Boolean.FALSE);
        }
        if (c == 'n') {
            return literal("null", null);
        }
        if (c == '-' || esDigito(c)) {
            return numero();
        }
        throw error(pos >= texto.length() ? "Se esperaba un valor" : "Carácter inesperado '" + c + "'");
    }

    private Map<String, Object> objeto() {
        pos++;
        Map<String, Object> mapa = new LinkedHashMap<>();
        saltarEspacios();
        if (mirar() == '}') {
            pos++;
            return mapa;
        }
        while (true) {
            saltarEspacios();
            if (mirar() != '"') {
                throw error("Se esperaba el nombre de un campo entre comillas");
            }
            String clave = cadena();
            saltarEspacios();
            esperar(':');
            saltarEspacios();
            mapa.put(clave, valor());
            saltarEspacios();
            char c = tomar();
            if (c == '}') {
                return mapa;
            }
            if (c != ',') {
                pos--;
                throw error("Se esperaba ',' o '}'");
            }
        }
    }

    private List<Object> lista() {
        pos++;
        List<Object> elementos = new ArrayList<>();
        saltarEspacios();
        if (mirar() == ']') {
            pos++;
            return elementos;
        }
        while (true) {
            saltarEspacios();
            elementos.add(valor());
            saltarEspacios();
            char c = tomar();
            if (c == ']') {
                return elementos;
            }
            if (c != ',') {
                pos--;
                throw error("Se esperaba ',' o ']'");
            }
        }
    }

    private String cadena() {
        pos++;
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (pos >= texto.length()) {
                throw error("Cadena sin cerrar");
            }
            char c = texto.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c < 0x20) {
                throw error("Carácter de control dentro de una cadena");
            }
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            char e = tomar();
            switch (e) {
                case '"', '\\', '/' -> sb.append(e);
                case 'b' -> sb.append('\b');
                case 'f' -> sb.append('\f');
                case 'n' -> sb.append('\n');
                case 'r' -> sb.append('\r');
                case 't' -> sb.append('\t');
                case 'u' -> sb.append(unicode());
                default -> throw error("Escape inválido '\\" + e + "'");
            }
        }
    }

    private char unicode() {
        if (pos + 4 > texto.length()) {
            throw error("Escape \\u incompleto");
        }
        try {
            char c = (char) Integer.parseInt(texto.substring(pos, pos + 4), 16);
            pos += 4;
            return c;
        } catch (NumberFormatException e) {
            throw error("Escape \\u inválido");
        }
    }

    private Object numero() {
        int inicio = pos;
        if (mirar() == '-') {
            pos++;
        }
        digitos();
        boolean decimal = false;
        if (mirar() == '.') {
            decimal = true;
            pos++;
            digitos();
        }
        if (mirar() == 'e' || mirar() == 'E') {
            decimal = true;
            pos++;
            if (mirar() == '+' || mirar() == '-') {
                pos++;
            }
            digitos();
        }
        String numero = texto.substring(inicio, pos);
        try {
            return decimal ? (Object) Double.valueOf(numero) : (Object) Long.valueOf(numero);
        } catch (NumberFormatException e) {
            throw error("Número fuera de rango: " + numero);
        }
    }

    private void digitos() {
        if (!esDigito(mirar())) {
            throw error("Se esperaba un dígito");
        }
        while (esDigito(mirar())) {
            pos++;
        }
    }

    private Object literal(String palabra, Object valor) {
        if (!texto.startsWith(palabra, pos)) {
            throw error("Se esperaba '" + palabra + "'");
        }
        pos += palabra.length();
        return valor;
    }

    private void esperar(char esperado) {
        if (mirar() != esperado) {
            throw error("Se esperaba '" + esperado + "'");
        }
        pos++;
    }

    private char mirar() {
        return pos < texto.length() ? texto.charAt(pos) : '\0';
    }

    private char tomar() {
        if (pos >= texto.length()) {
            throw error("El JSON terminó antes de tiempo");
        }
        return texto.charAt(pos++);
    }

    private void saltarEspacios() {
        while (pos < texto.length() && Character.isWhitespace(texto.charAt(pos))) {
            pos++;
        }
    }

    private static boolean esDigito(char c) {
        return c >= '0' && c <= '9';
    }

    private JsonInvalidoException error(String mensaje) {
        return new JsonInvalidoException(mensaje + " (posición " + pos + ")");
    }
}
