# Reportes de pruebas y cobertura

Resultado de `./mvnw clean verify` (BUILD SUCCESS, 6 módulos).

| Módulo | Pruebas JUnit 5 |
|---|---|
| plugins-java | 5 |
| adaptive-core | 51 |
| persistence | 16 |
| launcher | 23 |
| **Total** | **95** |

Los reportes se generan en `target/` de cada módulo (que Git ignora). Para la entrega se copian aquí:

| Qué | Dónde se genera | Copiar a |
|---|---|---|
| Resultado de pruebas | `<módulo>/target/surefire-reports/` | `docs/reportes/surefire/` |
| Cobertura (JaCoCo) | `<módulo>/target/site/jacoco/index.html` | `docs/reportes/jacoco/` |

Agrega también una captura de pantalla del `BUILD SUCCESS` final.
