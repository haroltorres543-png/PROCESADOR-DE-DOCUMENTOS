# Analizador adaptativo de texto

Proyecto final de POO (individual) · UTP · Java 21 + Scala 3.3 LTS · Maven

Sistema en Java que **cambia automáticamente la implementación** con la que analiza un archivo de texto
según dos métricas: el **tamaño del archivo** y la **latencia del análisis anterior**. Las implementaciones
son intercambiables porque cumplen un mismo contrato.

> **Estado: entrega final (semana 18)** — dos métricas, dos reglas, tres escenarios, configuración JSON,
> CRUD completo con JDBC, Reflection, plugin Scala, pruebas JUnit 5, cobertura JaCoCo y Doxygen.

## 1. Problema

Analizar archivos de texto de tamaños muy distintos con un solo algoritmo es ineficiente: uno detallado
es lento en archivos grandes, y uno rápido pierde información en archivos pequeños. Además, si el equipo
está lento, conviene bajar a un algoritmo más ligero. El sistema mide, decide y cambia la pieza
intercambiable sin modificar el resto de la aplicación.

Requisitos: [docs/requisitos.md](docs/requisitos.md) · Diagramas: [docs/diagrams/clases.md](docs/diagrams/clases.md) ·
Arquitectura: [docs/architecture.md](docs/architecture.md)

## 2. Cómo funciona

```
Archivo ─► Monitor ─► Reglas ─► Reflection ─► Plugin ─► Resultado ─► Registro + JDBC
           (2 métricas) (2)     (crea la       (A, B     (palabras,    (historial CRUD
                                 instancia)     o C)      líneas)       en H2)
```

**Métricas** (las mide el monitor):

| # | Métrica | Qué es |
|---|---|---|
| 1 | Tamaño | Bytes del archivo (1 KB = 1024 bytes) |
| 2 | Latencia | Milisegundos que tardó el análisis anterior |

**Reglas** (se consultan en este orden; la primera que decide gana):

| # | Regla | Decide |
|---|---|---|
| 2 | Por latencia | Si el análisis anterior tardó **más de 500 ms** → plugin C (ligero) |
| 1 | Por tamaño | menos de 10 KB → A · de 10 KB a 1 MB (inclusive) → B · más de 1 MB → C |

**Plugins**:

| Plugin | Clase | Lenguaje | Qué hace |
|---|---|---|---|
| A | `AnalizadorCompleto` | Java | Palabras, líneas y palabra más frecuente (todo en memoria) |
| B | `AnalizadorPorLineas` | Java | Lo mismo, leyendo línea por línea |
| C | `AnalizadorRapido` | **Scala** | Solo palabras y líneas (más ligero) |

Lo adaptativo está **entre el Monitor y el Plugin**: solo cambia la pieza intercambiable.

## 3. Módulos

```
analizador-adaptativo/
├── plugin-api/      contrato: interfaz AnalizadorTexto + ResultadoAnalisis
├── plugins-java/    Plugin A y Plugin B (con la clase abstracta AnalizadorBase)
├── plugins-scala/   Plugin C (Scala)
├── adaptive-core/   monitores, reglas, configuración JSON, cargador con Reflection y sistema adaptativo
├── persistence/     historial con JDBC (base H2): CRUD completo
├── launcher/        Main, escenarios, órdenes de consola y pruebas de integración
├── config/          adaptativo.json: plugins y límites
├── db/schema.sql    tabla del historial
├── Doxyfile         configuración de Doxygen
└── pom.xml          POM padre
```

Dependencias importantes:

- `adaptive-core` solo depende de `plugin-api`: **no conoce ningún plugin concreto**. Los crea por su nombre con Reflection.
- `persistence` implementa `RegistroEjecuciones` (interfaz definida en el core).
- `launcher` es el único que junta todo.

### Reflection

```java
Class<?> clase = Class.forName(nombreDeLaClase);                          // 1. descubre la clase por su nombre
Class<? extends AnalizadorTexto> tipo = clase.asSubclass(AnalizadorTexto.class); // 2. valida el contrato
AnalizadorTexto plugin = tipo.getDeclaredConstructor().newInstance();    // 3. construye la instancia
```

Está en `CargadorPlugins`. Si la clase no existe, no cumple el contrato, es abstracta o no tiene constructor
sin parámetros, lanza `PluginInvalidoException`. Por eso se puede agregar un plugin nuevo sin tocar el core.

### Configuración (JSON)

Los plugins y los límites están en [`config/adaptativo.json`](config/adaptativo.json), no en el código:

```json
{
  "plugins": {
    "pequeno": "pe.edu.utp.adaptativo.pluginsjava.AnalizadorCompleto",
    "mediano": "pe.edu.utp.adaptativo.pluginsjava.AnalizadorPorLineas",
    "grande":  "pe.edu.utp.adaptativo.pluginscala.AnalizadorRapido"
  },
  "reglas": {
    "tamano":   { "limitePequenoKB": 10, "limiteMedianoKB": 1024 },
    "latencia": { "limiteMs": 500 }
  }
}
```

Si el archivo no existe se usan esos mismos valores por defecto. Si está mal escrito, el programa lo dice y termina.

### Base de datos sin credenciales en GitHub

Los datos de conexión salen de variables de entorno o de un archivo `.env` (ignorado por Git).
Copia [`.env.example`](.env.example) como `.env` si quieres cambiarlos. Sin nada, usa una base H2 local en `data/`.

## 4. Compilar, probar y ejecutar

Requisito: **JDK 21** (`java -version` debe indicar 21). El proyecto incluye el Maven Wrapper:
no hace falta instalar Maven (la primera vez descarga Maven 3.9.9).

Windows (PowerShell: escribe `.\mvnw.cmd`; CMD: `mvnw.cmd`):

```bat
mvnw.cmd clean verify
mvnw.cmd clean install
mvnw.cmd -pl launcher exec:java
```

Linux / macOS:

```bash
./mvnw clean verify
./mvnw clean install
./mvnw -pl launcher exec:java
```

- `clean verify` compila Java y Scala, ejecuta todas las pruebas y genera la cobertura. **Es la comprobación oficial.**
- `clean install` deja los módulos listos para `exec:java`.
- El historial queda en `data/historial.mv.db` (no se sube a Git).
- Si en la consola de Windows los acentos se ven mal, ejecuta antes `chcp 65001`.

### Órdenes del programa

Se pasan con `-Dexec.args="..."` (en PowerShell: `"-Dexec.args=escenario 3"`):

| Orden | Qué hace |
|---|---|
| *(sin argumentos)* | Escenario 1 |
| `escenario 1`, `2`, `3` o `todos` | Escenarios de demostración |
| `analizar ARCHIVO` (o solo la ruta) | Analiza un archivo |
| `historial listar` | Lista el historial (**R**ead) |
| `historial ver ID` | Muestra una ejecución (**R**ead) |
| `historial actualizar ID MOTIVO` | Cambia el motivo de una ejecución (**U**pdate) |
| `historial eliminar ID` | Borra una ejecución (**D**elete) |
| `historial limpiar` | Borra todo el historial (**D**elete) |
| `ayuda` | Muestra las órdenes |

Cada análisis nuevo se guarda solo en el historial (**C**reate).

### Los tres escenarios

| Escenario | Qué muestra | Resultado esperado |
|---|---|---|
| 1 · Archivo pequeño | Regla por tamaño | Plugin A (Java) |
| 2 · El archivo crece | Regla por tamaño con 2 KB, 200 KB y 1,3 MB | Plugins A, B y C (Scala) |
| 3 · Latencia alta (simulada) | Regla por latencia: un reloj simulado hace que cada análisis tarde 800 ms | El mismo archivo pasa del plugin B al C |

Ejemplo: `mvnw.cmd -pl launcher exec:java "-Dexec.args=escenario 3"`.

## 5. Documentación del código (Doxygen)

Con [Doxygen](https://www.doxygen.nl) y Graphviz instalados:

```bash
doxygen Doxyfile
```

Abre `docs/doxygen/html/index.html`. Doxygen documenta las clases Java; el plugin Scala
se documenta en su propio archivo con comentarios Scaladoc.

## 6. Pruebas y cobertura

| Módulo | Qué prueba |
|---|---|
| `plugins-java` | Polimorfismo: A y B se usan solo por el contrato y dan el mismo resultado |
| `adaptive-core` | Límites de las reglas, latencia con reloj falso, Reflection, lector JSON, configuración y flujo completo |
| `persistence` | CRUD con JDBC, ids, latencia y actualización automática de bases antiguas |
| `launcher` | Los tres tamaños eligen A, B y C; **Java invoca a Scala**; escenarios y órdenes de consola |

El reporte de cobertura (JaCoCo) queda en `<módulo>/target/site/jacoco/index.html`.
