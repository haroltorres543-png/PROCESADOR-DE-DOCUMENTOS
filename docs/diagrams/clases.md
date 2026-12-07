# Diagrama de clases

> Los nombres de clases y métodos deben coincidir con tu código real. Ajusta lo que no coincida:
> la rúbrica pide un UML coherente con el código.

```mermaid
classDiagram
    direction LR

    class AnalizadorTexto {
        <<interface>>
        +analizar(Path archivo) ResultadoAnalisis
    }

    class ResultadoAnalisis {
        -int palabras
        -int lineas
        -String palabraFrecuente
        +getPalabras() int
        +getLineas() int
        +getPalabraFrecuente() Optional~String~
    }

    class AnalizadorCompleto {
        +analizar(Path archivo) ResultadoAnalisis
    }
    class AnalizadorPorLineas {
        +analizar(Path archivo) ResultadoAnalisis
    }
    class AnalizadorRapido {
        <<Scala>>
        +analizar(Path archivo) ResultadoAnalisis
    }

    class CargadorPlugins {
        +cargar(String nombreClase) AnalizadorTexto
    }

    class MonitorTamano {
        +medir(Path archivo) long
    }

    class ReglaPorTamano {
        +elegir(long bytes) String
    }

    class SistemaAdaptativo {
        -MonitorTamano monitor
        -ReglaPorTamano regla
        -CargadorPlugins cargador
        -RegistroEjecuciones registro
        +procesar(Path archivo) ResultadoAnalisis
    }

    class RegistroEjecuciones {
        <<interface>>
        +guardar(Ejecucion e)
        +listar() List~Ejecucion~
    }

    class RegistroJdbc {
        -String url
        +guardar(Ejecucion e)
        +listar() List~Ejecucion~
    }

    AnalizadorTexto <|.. AnalizadorCompleto
    AnalizadorTexto <|.. AnalizadorPorLineas
    AnalizadorTexto <|.. AnalizadorRapido
    AnalizadorTexto ..> ResultadoAnalisis : devuelve

    SistemaAdaptativo --> MonitorTamano
    SistemaAdaptativo --> ReglaPorTamano
    SistemaAdaptativo --> CargadorPlugins
    SistemaAdaptativo --> RegistroEjecuciones
    CargadorPlugins ..> AnalizadorTexto : crea por Reflection

    RegistroEjecuciones <|.. RegistroJdbc
```

## Módulos

| Módulo | Clases |
|---|---|
| `plugin-api` | `AnalizadorTexto`, `ResultadoAnalisis` |
| `plugins-java` | `AnalizadorCompleto`, `AnalizadorPorLineas` |
| `plugins-scala` | `AnalizadorRapido` |
| `adaptive-core` | `MonitorTamano`, `ReglaPorTamano`, `CargadorPlugins`, `SistemaAdaptativo`, `RegistroEjecuciones` |
| `persistence` | `RegistroJdbc` |
| `launcher` | `Main` |

## Notas de diseño
- **Polimorfismo:** el core usa siempre `AnalizadorTexto` y nunca una clase concreta.
- **Inversión de dependencias:** `RegistroEjecuciones` vive en el core y `persistence` la implementa.
- **Reflection:** `CargadorPlugins` crea el plugin a partir del nombre que le entrega la regla.
