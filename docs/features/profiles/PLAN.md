# PLAN: Home de Compás y Perfiles de Preparación (US01)

**SPEC de referencia:** [docs/features/profiles/SPEC.md](file:///media/goth/Z/Proyectos_Android/Compas/docs/features/profiles/SPEC.md)
**Versión de la spec revisada:** 2026-02-28
**Estado:** Aprobado <!-- Borrador | En revisión | Aprobado -->

<!-- PARA LA PERSONA
Copia esta plantilla como PLAN.md junto a la SPEC.md aprobada.
Este documento define la solución técnica. Una vez revisado, el agente puede
derivar TASKS.md con tareas, dependencias y comprobaciones.
-->

<!-- PARA EL AGENTE
- Lee la SPEC.md aprobada, las instrucciones del proyecto y MOBILE_GUIDELINES.md.
  Si falta un documento necesario o la spec no está aprobada, indícalo antes de avanzar.
- Inspecciona el repositorio. Referencia rutas verificadas y distingue las nuevas propuestas.
- Propón una solución proporcional al alcance y coherente con el proyecto.
  Reutiliza lo existente y justifica nuevas dependencias o cambios de arquitectura.
- Distingue hechos, decisiones confirmadas y propuestas. Consulta las decisiones
  no resueltas; haz pocas preguntas por vez y actualiza el plan con las respuestas.
- Referencia los requisitos y criterios por su ID, sin copiar toda la spec.
- Si una decisión cambia el comportamiento o alcance, vuelve a la spec y solicita
  confirmación. No resuelvas una duda de producto mediante una suposición técnica.
- Conserva estos comentarios. No implementes durante la planificación.
- Solicita aprobación antes de marcar el plan como Aprobado. La autorización
  para implementar debe ser explícita; no se deduce del estado de los documentos.
-->

## Contexto técnico verificado

| Componente o archivo existente | Ruta verificada | Responsabilidad y uso previsto |
| --- | --- | --- |
| `MainActivity.kt` | `app/src/main/java/com/example/compas/MainActivity.kt` | Punto de entrada Compose. Hospedará Koin y Navigation 3 setup. |
| `Theme.kt`, `Color.kt`, `Type.kt`, `Shape.kt` | `app/src/main/java/com/example/compas/ui/theme/` | Tema Stitch y Material 3 Expressive. |
| `CompasComponents.kt` | `app/src/main/java/com/example/compas/ui/components/` | Componentes M3 Expressive (wavy progress, mixed-shape buttons). |

## Solución propuesta

Diseño en capas (Clean Architecture):
1. **Domain:** Entidades puras (`PreparationProfile`, `PreparationEvent`, `ReminderConfig`, `ActionType`, `Priority`) y contrato `PreparationProfileRepository`.
2. **Data:** Persistencia Room (`ProfileEntity`, `EventEntity`, `ProfileDao`, `CompasDatabase`) y `PreparationProfileRepositoryImpl`.
3. **DI:** Módulos de Koin (`AppModule.kt`) e inicialización en `CompasApplication`.
4. **Navigation:** Integración con Navigation 3 (`NavGraph.kt`).
5. **Feature UI (`feature/profiles`):** `HomeScreen.kt` con 3 estados UI conmutados dinámicamente (`EmptyState`, `ListState`, `ActiveSessionState`), gestos Swipe con `SwipeToDismissBox` (Derecha: Editar, Izquierda: Eliminar), `ProfileEditorScreen.kt` y `HomeViewModel`.

## Módulos y componentes afectados

| Componente o ruta | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `domain/model/PreparationProfile.kt` | Crear | Modelos de dominio puros. | RF-01, RF-02, RF-03, RF-04 |
| `domain/repository/PreparationProfileRepository.kt` | Crear | Contrato de repositorio. | RF-01, RF-02, RF-03, RF-04 |
| `data/local/CompasDatabase.kt` | Crear | Base de datos Room, entities y DAO. | RF-01, RF-02, RF-03, RF-04 |
| `data/repository/PreparationProfileRepositoryImpl.kt` | Crear | Implementación con Room. | RF-01, RF-02, RF-03, RF-04 |
| `di/AppModule.kt` | Crear | Módulos de Koin (Database, Repository, ViewModels). | Infraestructura |
| `core/navigation/NavGraph.kt` | Crear | Enrutamiento con Navigation 3. | Infraestructura |
| `feature/profiles/HomeScreen.kt` | Crear | Pantalla unificada con 3 estados UI y Swipe Gestures. | RF-02, RF-03 |
| `feature/profiles/ProfileEditorScreen.kt` | Crear | Formulario de creación y edición. | RF-01, RF-03 |
| `feature/profiles/HomeViewModel.kt` | Crear | Estado reactivo con StateFlow. | RF-02, RF-03, RF-04 |

## Datos y contratos

- **Entities de Room:** `ProfileEntity` (id, name, estimatedDurationMinutes) y `EventEntity` (id, profileId, title, scheduledOffsetMinutes, priority, actionType).
- **Dao:** `ProfileDao` con `@Transaction` y `@Query("SELECT * FROM profiles")` retornando `Flow<List<ProfileWithEvents>>`.
- **Session Snapshot:** `PreparationProfile.createSessionSnapshot()` clona la instancia para aislamiento de la sesión activa.

## Estado, operaciones y errores

- `HomeScreenUiState`:
  - `Loading`: Durante la primera carga de Room.
  - `Empty`: Cuando no existen preparaciones en Room.
  - `Content`: Muestra la lista de preparaciones y el FAB.
  - `ActiveSession`: Muestra la tarjeta de sesión activa + lista "Guardadas" con la tarjeta correspondiente destacada en borde violeta y punto lima.
- **Gestos Swipe:** Utiliza `SwipeToDismissBox` de Material 3 para detectar la dirección del deslizamiento.

## Dependencias y configuración

- **Room:** `androidx.room:room-runtime`, `room-ktx`, `room-compiler` (KSP).
- **Koin:** `io.insert-koin:koin-androidx-compose`, `koin-android`.
- **Navigation 3:** `androidx.navigation3` / Compose Navigation 3.

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| CA-01 · RF-01 | Test unitario de `HomeViewModel` | Room en memoria vacío | Carga de estado `Empty` |
| CA-02 · RF-02 | Test unitario de `HomeViewModel` y Preview | Room con preparaciones | Carga de estado `Content` con FAB |
| CA-03 · RF-02 | Test unitario de `HomeViewModel` y Preview | Sesión activa en curso | Carga de estado `ActiveSession` |
| CA-04 · RF-03 | Test de UI en Compose | Swipe Derecha e Izquierda | Navegación a edición (derecha) o borrado (izquierda) |

**Comandos verificados para compilar y ejecutar tests:**
- `./gradlew :app:assembleDebug`
- `./gradlew :app:testDebugUnitTest`
- `./gradlew :app:lintDebug`

## Orden de implementación

1. **Documentación:** Actualizar `SPEC.md`, `PLAN.md` y `TASKS.md` en `docs/features/profiles/`.
2. **Rama Git:** Crear y cambiar a `feature/preparation-profiles-us01`.
3. **Gradle & Dependencias:** Añadir Room, Koin y Navigation 3.
4. **Capa Domain & Data:** Modelos, entidades Room, DAO, DB y Repositorio.
5. **Capa DI & Navegación:** `AppModule.kt`, `CompasApplication`, `NavGraph.kt`.
6. **Capa UI:** `HomeScreen.kt` (3 estados + Swipe), `ProfileCard.kt`, `ProfileEditorScreen.kt`, `HomeViewModel.kt`.
7. **Verificación:** Tests unitarios y comprobación de build.

## Riesgos y decisiones pendientes

- **Riesgos:** Ninguno identificado.
- **Decisiones pendientes:** Ninguna.
