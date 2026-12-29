# SPEC: Persistencia de Sesiones Activas, Notificaciones y Programación en Segundo Plano (US02)

**Estado:** Aprobada <!-- Borrador | En revisión | Aprobada -->

## Qué construimos y para quién

Sistema de ejecución de sesiones activas, persistencia robusta en Room, notificaciones persistentes (ongoing) con acciones interactivas (`Realizada` y `Todavía falta`), follow-up automáticos a los 1 y 2 minutos, y programación de alarmas mediante `AlarmManager`. Está dirigido a personas que cocinan y necesitan control de tiempos sin revisar constantemente la pantalla.

## Situación actual

La aplicación permite crear y gestionar perfiles de preparación y lanzar sesiones en memoria. Sin embargo, carece de persistencia en Room para sesiones activas, notificaciones persistentes y alarmas en segundo plano para sobrevivir al cierre de la aplicación o reinicio del dispositivo.

## Dentro del alcance

- **RF-01 (Persistencia de sesión en Room):** La sesión activa y sus eventos se persisten en tablas dedicadas (`active_sessions` y `active_session_events`) para aislarla de cambios en el perfil origen y asegurar su recuperación tras la muerte del proceso.
- **RF-02 (Notificación principal persistente):** Notificación ongoing con el nombre de la preparación y el próximo evento pendiente, equipada con acciones `Realizada` y `Todavía falta`.
- **RF-03 (Follow-ups automáticos):** Si un evento no recibe interacción, se programan follow-ups automáticos a 1 y 2 minutos. Tras el segundo follow-up, no se generan más recordatorios automáticos para ese evento.
- **RF-04 (Programación con AlarmManager y restauración tras reinicio):** Uso de `AlarmManager` para temporizadores precisos y un receptor `BOOT_COMPLETED` para restaurar alarmas tras un reinicio del dispositivo.
- **RF-05 (Pantalla de Sesión Activa):** Interfaz dedicada (`ActiveSessionScreen`) siguiendo M3 Expressive (cronómetro, controles de pausa/reanudar, listado de eventos y opción de finalizar).

## Fuera de alcance

- Control de electrodomésticos.
- Garantías de seguridad alimentaria.
- Sesiones múltiples simultáneas en el MVP.

## Flujo de usuario

1. Desde el Home, el usuario inicia una preparación tocando "Iniciar preparación".
2. La app navega a la pantalla de sesión activa y emite la notificación principal persistente en la barra de estado.
3. El usuario puede pausar/reanudar la sesión, marcar eventos como realizados desde la app o directamente desde los botones de acción de la notificación.
4. Si un evento vence y no es atendido, se disparan los follow-ups a los 1 y 2 minutos.

## Datos y reglas de negocio

- **Snapshot de sesión:** Inmutable respecto a la plantilla de perfil original.
- **Acciones idempotentes:** Las acciones de notificación deben procesarse de forma segura ante duplicados o clics repetidos.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Indicadores visuales M3 Expressive. |
| Sin datos | Mensaje indicando que no hay sesiones activas. |
| Muerte del proceso o reinicio | Restauración mediante Room y `BOOT_COMPLETED` alarmas. |
| Pausar sesión | Detiene el avance lógico y suspende recordatorios hasta reanudar. |

## Restricciones del pedido

- **Persistencia:** Room.
- **Inyección de Dependencias:** Koin.
- **Navegación:** Navigation 3.
- **Diseño:** Material 3 Expressive.

## Criterios de aceptación

- **CA-01 · RF-01:** Dado que hay una sesión en curso, cuando la app se cierra y se reabre, entonces la sesión activa se recupera desde Room.
- **CA-02 · RF-02:** Dado que una sesión está activa, cuando se muestra la notificación principal, entonces incluye las acciones `Realizada` y `Todavía falta` con `setOnlyAlertOnce(true)`.
- **CA-03 · RF-03:** Dado que un evento expira sin respuesta, cuando transcurren 1 y 2 minutos, entonces se emiten los dos follow-ups correspondientes y ninguno más.

## Escenarios de verificación

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Iniciar sesión, matar app y reabrir. | La sesión activa se recupera íntegramente. |
| CA-02 | Verificar notificación activa. | Presenta nombre, evento y botones de acción. |

## Decisiones pendientes

- Ninguna.
