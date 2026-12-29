# PLAN: Persistencia de Sesiones Activas, Notificaciones y Programación en Segundo Plano (US02)

**SPEC de referencia:** [docs/features/session/SPEC.md](file:///home/goth/Proyectos_Android/Compas/docs/features/session/SPEC.md)
**Versión de la spec revisada:** 2026-02-28
**Estado:** Aprobado <!-- Borrador | En revisión | Aprobado -->

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| `CompasDatabase.kt` | `app/src/main/java/com/example/compas/data/local/CompasDatabase.kt` | Base de datos Room principal. |
| `HomeViewModel.kt` | `app/src/main/java/com/example/compas/feature/profiles/HomeViewModel.kt` | ViewModel principal para inicio de sesiones. |

## Solución propuesta

Implementación en capas:
1. **Data:** Entidades `ActiveSessionEntity` y `ActiveSessionEventEntity`, DAO `ActiveSessionDao`, actualización de `CompasDatabase` (v2), y `ActiveSessionRepositoryImpl`.
2. **Domain:** Modelo `ActiveSession` y contrato `ActiveSessionRepository`.
3. **Notifications & Scheduling:** `NotificationHelper` para la barra de estado y `AlarmScheduler` para temporizadores.
4. **UI:** `ActiveSessionScreen.kt` y `ActiveSessionViewModel.kt` siguiendo M3 Expressive.

## Módulos y componentes afectados

| Componente o ruta | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `data/local/ActiveSessionEntity.kt` | Crear | Tabla Room para sesiones activas. | RF-01 |
| `data/local/ActiveSessionEventEntity.kt` | Crear | Tabla Room para eventos de sesión. | RF-01 |
| `data/local/ActiveSessionDao.kt` | Crear | Operaciones DAO de sesiones. | RF-01 |
| `notifications/NotificationHelper.kt` | Crear | Gestión de notificaciones ongoing. | RF-02, RF-03 |
| `feature/session/ActiveSessionScreen.kt` | Crear | Pantalla UI de sesión activa. | RF-05 |

## Datos y contratos

- Tablas Room: `active_sessions` y `active_session_events` con relación de cascada.

## Estado, operaciones y errores

- Observación reactiva mediante `Flow<ActiveSession?>` desde Room.

## Dependencias y configuración

- Room, Koin, Navigation 3, Material 3 Expressive.

## Estrategia de validación

- Compilación con `./gradlew :app:assembleDebug`
- Tests unitarios con `./gradlew :app:testDebugUnitTest`
- Lint con `./gradlew :app:lintDebug`

## Orden de implementación

1. **Documentación:** `SPEC.md`, `PLAN.md`, `TASKS.md` en `docs/features/session/`.
2. **Data & Domain:** Entidades, DAO, Repositorio.
3. **Notifications & Scheduling:** Canales y helpers de notificación.
4. **UI & ViewModel:** `ActiveSessionScreen` y `ActiveSessionViewModel`.
5. **Verificación:** Tests y compilación.

## Riesgos y decisiones pendientes

- Ninguno.
