package pe.edu.utp.adaptativo.core;

/**
 * Decisión de la regla: qué clase de plugin usar y por qué.
 *
 * @param clasePlugin nombre completo de la clase del plugin
 * @param motivo      explicación legible de la decisión
 */
public record Decision(String clasePlugin, String motivo) {
}
