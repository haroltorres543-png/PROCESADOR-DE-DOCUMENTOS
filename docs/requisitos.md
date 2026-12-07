# Requisitos del sistema

Proyecto final de POO · Analizador adaptativo de texto · Java 21 + Scala 3.3 LTS · Maven

## 1. Problema
Analizar archivos de texto de tamaños muy distintos con un solo algoritmo es ineficiente: uno detallado es lento
en archivos grandes y uno rápido pierde información en archivos pequeños. El sistema mide el tamaño del archivo
y elige la implementación adecuada sin modificar el resto de la aplicación.

## 2. Requisitos funcionales

| ID | Requisito |
|---|---|
| RF-01 | El sistema recibe la ruta de un archivo de texto como entrada. |
| RF-02 | El monitor mide el tamaño del archivo en bytes. |
| RF-03 | Una regla elige el plugin según el tamaño: menos de 10 KB → A; de 10 KB a 1 MB → B; más de 1 MB → C. |
| RF-04 | El plugin elegido se descubre, valida y crea por nombre mediante Reflection (`CargadorPlugins`). |
| RF-05 | El plugin analiza el archivo y devuelve un `ResultadoAnalisis` (palabras, líneas y, según el plugin, la palabra más frecuente). |
| RF-06 | El sistema registra cada ejecución: archivo, tamaño, plugin usado, motivo y resultado. |
| RF-07 | El registro se guarda en una base de datos H2 mediante JDBC. |
| RF-08 | El historial se puede consultar (listar). |
| RF-09 | Un plugin nuevo se puede agregar sin modificar el core. |

## 3. Requisitos funcionales pendientes (entrega final, semana 18)

| ID | Requisito |
|---|---|
| RF-10 | Segunda métrica de monitoreo (por ejemplo, cantidad de líneas o tiempo de ejecución). |
| RF-11 | Segunda regla de adaptación. |
| RF-12 | Tres escenarios ejecutables que muestren el cambio automático de plugin. |
| RF-13 | CRUD completo del historial (crear, listar, actualizar y eliminar). |
| RF-14 | Configuración en JSON (nombres de plugins y umbrales). |

## 4. Requisitos no funcionales

| ID | Requisito |
|---|---|
| RNF-01 | Java 21 y Scala 3.3.x con versiones fijas (sin "latest"). |
| RNF-02 | Maven multi-módulo con Maven Wrapper (`./mvnw clean verify` debe terminar en BUILD SUCCESS). |
| RNF-03 | El contrato del plugin está definido en Java (`plugin-api`). |
| RNF-04 | `adaptive-core` depende solo de `plugin-api`: no conoce ningún plugin concreto. |
| RNF-05 | Sin credenciales en el repositorio: se usa `.env` (ignorado) y `.env.example`. |
| RNF-06 | Pruebas con JUnit 5 en todos los módulos. |
| RNF-07 | Documentación con Doxygen, diagramas y README. |
| RNF-08 | Repositorio de GitHub con aportes individuales repartidos en el tiempo. |

## 5. Restricciones
- Al menos un plugin escrito en Scala y dos en Java, intercambiables por el mismo contrato.
- Los umbrales usan 1 KB = 1024 bytes. Un archivo de exactamente 10 KB usa el plugin B, y uno de exactamente 1 MB también.

## 6. Criterios de aceptación del 60 % (semana 14)
- [x] Core adaptativo, Reflection, plugin Scala, JDBC, Doxygen y primer escenario.
- [ ] `./mvnw clean verify` termina en BUILD SUCCESS desde un clon limpio del repositorio.
- [ ] Java invoca el plugin Scala mediante el mismo contrato (prueba del `launcher`).
