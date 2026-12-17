# Apocalipsis zombi: simulación concurrente en Java

Simulación de un apocalipsis zombi con **cientos de hilos** que comparten recursos. Hecha para la asignatura *Programación Concurrente* (Grado en Matemáticas y Computación). Los humanos salen del refugio por túneles hacia zonas de riesgo, recogen comida y vuelven. Los zombis los atacan, y un humano mordido pasa a ser zombi. Todo se ve en tiempo real en una interfaz **JavaFX**, y otro proceso puede monitorizar y pausar la simulación por **RMI**.

## Qué se practica

| Concepto | Dónde |
|---|---|
| Hilos (`Thread`) con ciclo de vida propio | `Humano`, `Zombi` |
| Exclusión mutua y condiciones (`ReentrantLock`, `Condition`) | `Juego`, `Tunel`, `ZonaRiesgo` |
| Túneles de paso único con prioridad para quien vuelve al refugio | `Tunel` |
| Colas bloqueantes para el comedor | `Juego` (`LinkedBlockingDeque`) |
| Pausa y reanudación global de todos los hilos | `Juego.pausar()` / `reanudar()` |
| Objetos remotos y cliente de monitorización | `MonitorRemoto`, `ServidorRMI`, `ClienteMonitor` |
| Registro de eventos | `Config_log` (`java.util.logging`) |

El diagrama de clases está en [`docs/diagrama_clases.puml`](docs/diagrama_clases.puml) (PlantUML).

## Ejecutar

Requiere JDK 22 o posterior (el `pom.xml` usa `source`/`target` 22). Maven se descarga solo con el wrapper.

```bash
./mvnw clean javafx:run          # simulación con interfaz (arranca también el servidor RMI)
```

Con la simulación en marcha, el monitor remoto se lanza desde el IDE ejecutando `com.example.trabajo.ClienteMonitor`. Se conecta a `localhost:1099` y muestra los humanos por zona, los zombis y el ranking de zombis, con un botón para pausar y reanudar.

## Autoría

Trabajo en pareja: Adrián (`adralegar-blip`) y `CarMa1207`.

## Cambios respecto a la entrega

- `ServidorRMI` creaba el registro y exportaba el objeto dos veces, lo que lanzaba una excepción al arrancar. Ahora se registra una sola vez.
- Las pausas entre la llegada de humanos se truncaban a segundos enteros por un *cast* mal colocado. Ahora quedan en el rango [0,5 s; 2 s].
- Se han quitado de la entrega los binarios compilados (`target/`), la configuración del IDE y los logs.
