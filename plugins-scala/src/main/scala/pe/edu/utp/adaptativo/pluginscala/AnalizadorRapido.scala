package pe.edu.utp.adaptativo.pluginscala

import java.io.{BufferedReader, InputStreamReader}
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path}

import pe.edu.utp.adaptativo.api.{AnalizadorTexto, ResultadoAnalisis}

import scala.util.Using

/**
 * Plugin C (Scala): analiza archivos grandes de forma ligera.
 *
 * Solo cuenta palabras y líneas (no guarda un mapa de frecuencias), por eso usa
 * muy poca memoria. Implementa el mismo contrato Java [[AnalizadorTexto]],
 * así que el núcleo lo usa sin saber que está escrito en Scala.
 *
 * Una palabra es una secuencia de letras o números, igual que en los plugins Java.
 */
class AnalizadorRapido extends AnalizadorTexto {

  override def analizar(archivo: Path): ResultadoAnalisis = {
    val lector = new BufferedReader(
      new InputStreamReader(Files.newInputStream(archivo), StandardCharsets.UTF_8)
    )
    Using.resource(lector) { entrada =>
      var lineas = 0L
      var palabras = 0L
      var linea = entrada.readLine()
      while (linea != null) {
        lineas += 1
        palabras += contarPalabras(linea)
        linea = entrada.readLine()
      }
      ResultadoAnalisis.basico(palabras, lineas)
    }
  }

  /** Cuenta las secuencias de letras o números de una línea. */
  private def contarPalabras(linea: String): Long = {
    var cuenta = 0L
    var enPalabra = false
    var i = 0
    while (i < linea.length) {
      val punto = linea.codePointAt(i)
      val esParte = esLetraONumero(punto)
      if (esParte && !enPalabra) cuenta += 1
      enPalabra = esParte
      i += Character.charCount(punto)
    }
    cuenta
  }

  private def esLetraONumero(punto: Int): Boolean = {
    if (Character.isLetter(punto)) {
      true
    } else {
      val tipo = Character.getType(punto)
      tipo == Character.DECIMAL_DIGIT_NUMBER ||
      tipo == Character.LETTER_NUMBER ||
      tipo == Character.OTHER_NUMBER
    }
  }
}
