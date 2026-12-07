# Arquitectura

## Idea central
El sistema cambia **una sola pieza** (el analizador de texto) según dos métricas medidas.
Todos los analizadores cumplen el mismo contrato, así que el resto de la aplicación no cambia.

```mermaid
flowchart LR
    A[Archivo] --> B[Monitor<br/>tamaño + latencia]
    B --> C[Reglas<br/>latencia, luego tamaño]
    C --> D[Reflection<br/>CargadorPlugins]
    D --> E[Plugin A, B o C]
    E --> F[ResultadoAnalisis]
    F --> G[Registro + JDBC<br/>CRUD]
    E -. latencia .-> B
```

La flecha punteada es la realimentación: lo que tardó el análisis se mide y se usa en la siguiente decisión.

## Módulos y dependencias

```mermaid
flowchart TD
    launcher --> adaptive-core
    launcher --> persistence
    launcher --> plugins-java
    launcher --> plugins-scala
    adaptive-core --> plugin-api
    plugins-java --> plugin-api
    plugins-scala --> plugin-api
    persistence --> adaptive-core
```

| Módulo | Responsabilidad |
|---|---|
| `plugin-api` | Contrato `AnalizadorTexto` y `ResultadoAnalisis` |
| `plugins-java` | `AnalizadorBase` (abstracta), Plugin A (completo) y Plugin B (por líneas) |
| `plugins-scala` | Plugin C (rápido, Scala) |
| `adaptive-core` | Monitores, reglas, configuración JSON, `CargadorPlugins` (Reflection), `SistemaAdaptativo` y la interfaz `RegistroEjecuciones` |
| `persistence` | `RegistroJdbc`: CRUD del historial en H2 y `ConfiguracionBd` (sin credenciales en el código) |
| `launcher` | `Main`, `Aplicacion` (órdenes), `Escenarios` y `Ensamblador` |

## Decisiones de diseño
1. **El core solo conoce el contrato.** Los plugins se crean por nombre con Reflection y se validan con `asSubclass(AnalizadorTexto.class)` antes de instanciarlos.
2. **Java invoca Scala por el mismo contrato.** El plugin C implementa la interfaz Java; el core no sabe en qué lenguaje está escrito.
3. **Persistencia detrás de una interfaz.** `adaptive-core` define `RegistroEjecuciones` y `persistence` la implementa, así el core no depende de JDBC.
4. **Reglas intercambiables.** Cada regla implementa `Regla`; el sistema las consulta en orden y gana la primera que decide.
5. **Configuración fuera del código.** Los nombres de plugins y los límites viven en `config/adaptativo.json` (con un lector JSON propio, sin librerías externas).
6. **Reloj inyectable.** El escenario 3 simula la latencia con un reloj falso, así la demostración es siempre igual.

## Reglas de adaptación

| Orden | Regla | Condición | Plugin |
|---|---|---|---|
| 1.º | Por latencia | El análisis anterior tardó más de 500 ms | C · `AnalizadorRapido` (Scala) |
| 2.º | Por tamaño | Tamaño < 10 KB | A · `AnalizadorCompleto` (Java) |
| 2.º | Por tamaño | 10 KB ≤ tamaño ≤ 1 MB | B · `AnalizadorPorLineas` (Java) |
| 2.º | Por tamaño | Tamaño > 1 MB | C · `AnalizadorRapido` (Scala) |

(1 KB = 1024 bytes. Un archivo de exactamente 10 KB usa el plugin B, y uno de exactamente 1 MB también.)
