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
        +getPalabras() long
        +getLineas() long
        +getPalabraFrecuente() Optional~String~
    }

    class AnalizadorBase {
        <<abstract>>
        +analizar(Path) ResultadoAnalisis
        #procesar(Path)* ResultadoAnalisis
        #palabrasDe(String)$ Stream~String~
        #masFrecuente(Map)$ Optional~String~
    }
    class AnalizadorCompleto {
        #procesar(Path) ResultadoAnalisis
    }
    class AnalizadorPorLineas {
        #procesar(Path) ResultadoAnalisis
    }
    class AnalizadorRapido {
        <<Scala>>
        +analizar(Path) ResultadoAnalisis
    }

    class MonitorTamano {
        +medir(Path archivo) long
    }
    class ReglaPorTamano {
        -long limitePequeno
        -long limiteMediano
        +elegir(long bytes) Decision
    }
    class Decision {
        <<record>>
        +clasePlugin String
        +motivo String
    }
    class CargadorPlugins {
        +cargar(String nombreClase) AnalizadorTexto
    }
    class PluginInvalidoException
    class SistemaAdaptativo {
        +procesar(Path archivo) Ejecucion
    }
    class Ejecucion {
        <<record>>
        +id Long
        +fechaHora LocalDateTime
        +archivo String
        +tamanoBytes long
        +plugin String
        +motivo String
        +palabras long
        +lineas long
        +palabraFrecuente String
    }
    class RegistroEjecuciones {
        <<interface>>
        +guardar(Ejecucion)
        +listar() List~Ejecucion~
    }
    class RegistroJdbc {
        -ConfiguracionBd configuracion
        +guardar(Ejecucion)
        +listar() List~Ejecucion~
    }
    class ConfiguracionBd {
        <<record>>
        +url String
        +usuario String
        +clave String
        +cargar()$ ConfiguracionBd
    }
    class Ensamblador {
        +crear(RegistroEjecuciones)$ SistemaAdaptativo
    }
    class Main

    AnalizadorTexto <|.. AnalizadorBase
    AnalizadorBase <|-- AnalizadorCompleto
    AnalizadorBase <|-- AnalizadorPorLineas
    AnalizadorTexto <|.. AnalizadorRapido
    AnalizadorTexto ..> ResultadoAnalisis : devuelve

    SistemaAdaptativo o-- MonitorTamano
    SistemaAdaptativo o-- ReglaPorTamano
    SistemaAdaptativo o-- CargadorPlugins
    SistemaAdaptativo o-- RegistroEjecuciones
    SistemaAdaptativo ..> Ejecucion : crea
    ReglaPorTamano ..> Decision : devuelve
    CargadorPlugins ..> AnalizadorTexto : crea por Reflection
    CargadorPlugins ..> PluginInvalidoException : lanza

    RegistroEjecuciones <|.. RegistroJdbc
    RegistroJdbc --> ConfiguracionBd

    Ensamblador ..> SistemaAdaptativo : arma
    Main ..> Ensamblador
    Main ..> RegistroJdbc
```

## Módulos

| Módulo | Clases |
|---|---|
| `plugin-api` | `AnalizadorTexto`, `ResultadoAnalisis` |
| `plugins-java` | `AnalizadorBase`, `AnalizadorCompleto`, `AnalizadorPorLineas` |
| `plugins-scala` | `AnalizadorRapido` |
| `adaptive-core` | `MonitorTamano`, `ReglaPorTamano`, `Decision`, `CargadorPlugins`, `PluginInvalidoException`, `SistemaAdaptativo`, `Ejecucion`, `RegistroEjecuciones`, `RegistroException`, `Tamanos` |
| `persistence` | `RegistroJdbc`, `ConfiguracionBd` |
| `launcher` | `Ensamblador`, `Main` |

## Conceptos de POO que aparecen
- **Encapsulamiento:** `ResultadoAnalisis` es inmutable, con constructor privado y fábricas estáticas.
- **Clase abstracta y herencia:** `AnalizadorBase` (método plantilla) y sus dos hijas Java.
- **Interfaces y polimorfismo:** el núcleo solo usa `AnalizadorTexto` y `RegistroEjecuciones`.
- **Composición:** `SistemaAdaptativo` se arma con monitor, regla, cargador y registro.
- **Colecciones, genéricos, streams y lambdas:** conteo de frecuencias en `AnalizadorBase` y los plugins Java.
