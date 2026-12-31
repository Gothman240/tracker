# Tasks - Creación y Configuración de Eventos de Preparación (US03)

- `[x]` **Task 1: Data & Domain Layer for Custom Actions** (RF-04, RF-05, RF-08)
  - Create `CustomActionEntity` in `data/local/entity/`
  - Create `CustomActionDao` in `data/local/dao/`
  - Update `CompasDatabase` to v3 with `CustomActionEntity` and `CustomActionDao`
  - Implement `CustomActionRepository` and `CustomActionRepositoryImpl`
  - Validation: Room DAO unit tests for custom action persistence

- `[x]` **Task 2: Reusable UI Components with Previews** (RF-01, RF-02, RF-05, RF-09)
  - Implement `CompasActionChip` in `ui/components/` with icon -> checkmark animation and long-press haptic feedback
  - Implement `CompasConfirmationDialog` in `ui/components/` for action deletion confirmation
  - Validation: `@Preview` functions for light and dark themes on each component

- `[x]` **Task 3: EventEditorViewModel & Form Logic** (RF-03, RF-04, RF-05, RF-07)
  - Implement `EventEditorViewModel` to manage state, custom actions from Room, validation, and offset clamping
  - Validation: Unit tests for `EventEditorViewModel` state transitions and custom action saving/deleting

- `[x]` **Task 4: Full-Screen EventEditorScreen & Navigation** (RF-01, RF-03, RF-06, RF-07, RF-09)
  - Implement `EventEditorScreen` matching wireframes `estado_1.png` and `estado_2.png`
  - Add `EventEditorRoute` to `NavRoutes.kt` and wire up full-screen navigation in `NavigationWrapper.kt`
  - Register Koin dependencies in `AppModule.kt`
  - Validation: `@Preview` for `EventEditorScreen` and navigation integration test

- `[x]` **Task 5: Verification & Integration Testing**
  - Run `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:lintDebug`
  - Verify overall event creation flow, custom action persistence, and delete confirmation dialog
