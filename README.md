# Analizador adaptativo de texto

Proyecto final de POO (individual) · UTP · Java 21 + Scala 3.3 LTS · Maven

Sistema en Java que **cambia automáticamente la implementación** con la que analiza un archivo de texto
según su tamaño. Las implementaciones son intercambiables porque cumplen un mismo contrato.

> **Estado: avance semana 14 (60 %)** — core adaptativo, Reflection, plugin Scala, JDBC, Doxygen y primer escenario.
> Falta para la entrega final (semana 18): configuración JSON, tres escenarios en pantalla, cobertura y presentación.

## 1. Problema

Analizar archivos de texto de tamaños muy distintos con un solo algoritmo es ineficiente: uno detallado
es lento en archivos grandes, y uno rápido pierde información en archivos pequeños. El sistema mide el
tamaño del archivo y elige el algoritmo adecuado, sin modificar el resto de la aplicación.

Requisitos: [docs/requisitos.md](docs/requisitos.md) · Diagramas: [docs/diagrams/clases.md](docs/diagrams/clases.md)

## 2. Cómo funciona

```
Archivo ─► Monitor ─► Regla ─► Reflection ─► Plugin ─► Resultado ─► Registro + JDBC
           (tamaño)   (elige)  (crea la       (A, B     (palabras,   (historial en
                               instancia)      o C)      líneas)      base de datos)
```

| Archivo pesa | Plugin | Lenguaje | Qué hace |
|---|---|---|---|
| menos de 10 KB | A · `AnalizadorCompleto` | Java | Palabras, líneas y palabra más frecuente (todo en memoria) |
| 10 KB a 1 MB | B · `AnalizadorPorLineas` | Java | Lo mismo, leyendo línea por línea |
| más de 1 MB | C · `AnalizadorRapido` | **Scala** | Solo palabras y líneas (más ligero) |

Lo adaptativo está **entre el Monitor y el Plugin**: solo cambia la pieza intercambiable.

## 3. Módulos

```
analizador-adaptativo/
├── plugin-api/      contrato: interfaz AnalizadorTexto + ResultadoAnalisis
├── plugins-java/    Plugin A y Plugin B
├── plugins-scala/   Plugin C (Scala)
├── adaptive-core/   monitor, regla, cargador con Reflection y sistema adaptativo
├── persistence/     historial con JDBC (base H2)
├── launcher/        Main (primer escenario) y pruebas de integración
├── db/schema.sql    tabla del historial
├── Doxyfile         configuración de Doxygen
└── pom.xml          POM padre
```

Dependencias importantes:

- `adaptive-core` solo depende de `plugin-api`: **no conoce ningún plugin concreto**. Los crea por su nombre con Reflection.
- `persistence` implementa `RegistroEjecuciones` (interfaz definida en el core).
- `launcher` es el único que junta todo.

### Reflection en una línea

```java
Class<?> clase = Class.forName(nombreDeLaClase);            // busca la clase por su nombre
AnalizadorTexto plugin = (AnalizadorTexto) clase.getDeclaredConstructor().newInstance(); // crea la instancia
```

Está en `CargadorPlugins`. Por eso se puede agregar un plugin nuevo sin tocar el core.

## 4. Compilar, probar y ejecutar

Requisito: **JDK 21** (`java -version` debe indicar 21). El proyecto incluye el Maven Wrapper:
no hace falta instalar Maven (la primera vez descarga Maven 3.9.9).

Windows:

```bat
mvnw.cmd -version
mvnw.cmd clean install
mvnw.cmd -pl launcher exec:java
```

Linux / macOS:

```bash
./mvnw -version
./mvnw clean install
./mvnw -pl launcher exec:java
```

- `clean install` compila Java y Scala, ejecuta todas las pruebas y deja los módulos listos.
- `-pl launcher exec:java` ejecuta el escenario 1. Para probar otros tamaños, pasa un archivo:
  `mvnw.cmd -pl launcher exec:java -Dexec.args="C:\ruta\archivo.txt"`.
- El historial queda en `data/historial.mv.db` (no se sube a Git).

Si en la consola de Windows los acentos se ven mal, ejecuta antes `chcp 65001`.

## 5. Documentación del código (Doxygen)

Con [Doxygen](https://www.doxygen.nl) y Graphviz instalados:

```bash
doxygen Doxyfile
```

Abre `docs/doxygen/html/index.html`. Doxygen documenta las clases Java; el plugin Scala
se documenta en su propio archivo con comentarios Scaladoc.

## 6. Pruebas

| Módulo | Qué prueba |
|---|---|
| `plugins-java` | Polimorfismo: A y B se usan solo por el contrato y dan el mismo resultado |
| `adaptive-core` | Límites de la regla, Reflection (clase inexistente / sin contrato) y flujo completo |
| `persistence` | Guardar y listar el historial con JDBC |
| `launcher` | Los tres tamaños eligen A, B y C; **Java invoca a Scala** mediante el mismo contrato |

## 7. Plan de entregas

- [x] Semana 9 (30 %): GitHub, problema, requisitos, UML, POM, contrato y dos plugins Java
- [x] Semana 14 (60 %): core adaptativo, Reflection, plugin Scala, JDBC, Doxygen y primer escenario
- [ ] Semana 18: configuración JSON, tres escenarios, reporte de cobertura, `docs/architecture.md`, `.env.example` y presentación
