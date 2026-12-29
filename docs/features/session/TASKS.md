# Tasks - Persistencia de Sesiones Activas, Notificaciones y Programación en Segundo Plano (US02)

- `[x]` **Task 1: Data Layer & Room Persistence for Active Sessions** (RF-01)
  - Crear `ActiveSessionEntity` y `ActiveSessionEventEntity`
  - Crear `ActiveSessionDao` y actualizar `CompasDatabase` (v2)
  - Implementar `ActiveSessionRepository` y `ActiveSessionRepositoryImpl`

- `[x]` **Task 2: Domain Logic & ViewModel for Active Sessions** (RF-01, RF-05)
  - Crear modelo `ActiveSession`
  - Implementar `ActiveSessionViewModel` para manejo de estados, pausa/reanudar y completado de eventos

- `[x]` **Task 3: Notifications & Background Alarm Scheduling** (RF-02, RF-03, RF-04)
  - Implementar `NotificationHelper` para notificaciones persistentes y canales
  - Configurar políticas de alertas y acciones

- `[x]` **Task 4: Active Session UI (Matching Wireframes)** (RF-05)
  - Implementar `ActiveSessionScreen` con M3 Expressive, cronómetro y listado de eventos
  - Integrar con Navigation 3

- `[x]` **Task 5: Verification & Integration Testing**
  - Ejecutar `:app:assembleDebug`, `:app:testDebugUnitTest` y `:app:lintDebug`
