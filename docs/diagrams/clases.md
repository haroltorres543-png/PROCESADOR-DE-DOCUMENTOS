# Diagrama de clases

Coincide con el código de los módulos del proyecto.

```mermaid
classDiagram
    direction LR

    class AnalizadorTexto {
        <<interface>>
        +nombre() String
        +analizar(Path archivo) ResultadoAnalisis
    }
    class ResultadoAnalisis {
        <<inmutable>>
        -long palabras
        -long lineas
        -String palabraFrecuente
        +basico(long, long)$ ResultadoAnalisis
        +completo(long, long, String)$ ResultadoAnalisis
        +getPalabraFrecuente() Optional~String~
    }
    class AnalizadorBase {
        <<abstract>>
        +analizar(Path) ResultadoAnalisis
        #procesar(Path)* ResultadoAnalisis
        #palabrasDe(String)$ Stream~String~
    }
    class AnalizadorCompleto
    class AnalizadorPorLineas
    class AnalizadorRapido {
        <<Scala>>
    }

    class MonitorTamano {
        +medir(Path) long
    }
    class MonitorLatencia {
        +ultimaMs() long
        +registrar(long)
    }
    class Metricas {
        <<record>>
        +tamanoBytes long
        +latenciaUltimaMs long
    }
    class Regla {
        <<interface>>
        +evaluar(Metricas) Optional~Decision~
    }
    class ReglaPorTamano {
        +elegir(long bytes) Decision
    }
    class ReglaPorLatencia
    class Decision {
        <<record>>
        +clasePlugin String
        +motivo String
    }
    class CargadorPlugins {
        +cargar(String nombreClase) AnalizadorTexto
    }
    class SistemaAdaptativo {
        +procesar(Path archivo) Ejecucion
    }
    class Ejecucion {
        <<record>>
        +id Long
        +archivo String
        +tamanoBytes long
        +plugin String
        +motivo String
        +latenciaMs long
        +conId(long) Ejecucion
        +conMotivo(String) Ejecucion
    }

    class ConfiguracionSistema {
        <<record>>
        +cargar(Path)$ ConfiguracionSistema
        +desdeTexto(String)$ ConfiguracionSistema
        +reglas() List~Regla~
    }
    class MiniJson {
        +parsear(String)$ Object
    }

    class RegistroEjecuciones {
        <<interface>>
        +guardar(Ejecucion) long
        +listar() List~Ejecucion~
        +buscar(long) Optional~Ejecucion~
        +actualizar(Ejecucion) boolean
        +eliminar(long) boolean
        +eliminarTodo() int
    }
    class RegistroJdbc
    class ConfiguracionBd {
        <<record>>
        +cargar()$ ConfiguracionBd
    }

    class Ensamblador {
        +crear(RegistroEjecuciones, ConfiguracionSistema)$ SistemaAdaptativo
    }
    class Aplicacion {
        +ejecutar(String...) int
    }
    class Escenarios {
        +ejecutar(String)
    }
    class Main

    AnalizadorTexto <|.. AnalizadorBase
    AnalizadorBase <|-- AnalizadorCompleto
    AnalizadorBase <|-- AnalizadorPorLineas
    AnalizadorTexto <|.. AnalizadorRapido
    AnalizadorTexto ..> ResultadoAnalisis : devuelve

    Regla <|.. ReglaPorTamano
    Regla <|.. ReglaPorLatencia
    Regla ..> Metricas : lee
    Regla ..> Decision : devuelve

    SistemaAdaptativo o-- MonitorTamano
    SistemaAdaptativo o-- MonitorLatencia
    SistemaAdaptativo o-- "1..*" Regla
    SistemaAdaptativo o-- CargadorPlugins
    SistemaAdaptativo o-- RegistroEjecuciones
    SistemaAdaptativo ..> Ejecucion : crea
    CargadorPlugins ..> AnalizadorTexto : crea por Reflection

    ConfiguracionSistema ..> MiniJson : lee con
    ConfiguracionSistema ..> Regla : arma

    RegistroEjecuciones <|.. RegistroJdbc
    RegistroJdbc --> ConfiguracionBd

    Ensamblador ..> SistemaAdaptativo : arma
    Escenarios ..> Ensamblador
    Aplicacion ..> Escenarios
    Aplicacion ..> RegistroEjecuciones
    Main ..> Aplicacion
```

## Módulos

| Módulo | Clases |
|---|---|
| `plugin-api` | `AnalizadorTexto`, `ResultadoAnalisis` |
| `plugins-java` | `AnalizadorBase`, `AnalizadorCompleto`, `AnalizadorPorLineas` |
| `plugins-scala` | `AnalizadorRapido` |
| `adaptive-core` | `MonitorTamano`, `MonitorLatencia`, `Metricas`, `Regla`, `ReglaPorTamano`, `ReglaPorLatencia`, `Decision`, `CargadorPlugins`, `SistemaAdaptativo`, `Ejecucion`, `RegistroEjecuciones`, `ConfiguracionSistema`, `MiniJson`, `Tamanos` y las excepciones |
| `persistence` | `RegistroJdbc`, `ConfiguracionBd` |
| `launcher` | `Ensamblador`, `Aplicacion`, `Escenarios`, `Informe`, `RelojSimulado`, `Main` |

## Conceptos de POO que aparecen
- **Encapsulamiento:** `ResultadoAnalisis` es inmutable, con constructor privado y fábricas estáticas.
- **Clase abstracta y herencia:** `AnalizadorBase` (método plantilla) y sus dos hijas Java.
- **Interfaces y polimorfismo:** el núcleo solo usa `AnalizadorTexto`, `Regla` y `RegistroEjecuciones`.
- **Composición:** `SistemaAdaptativo` se arma con monitores, reglas, cargador y registro.
- **Colecciones, genéricos, streams y lambdas:** frecuencias de palabras, lista de reglas y reloj inyectable.
