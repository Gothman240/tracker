# TASKS: Home de Compás y Perfiles de Preparación (US01)

- `[x]` **TASK-01:** Actualizar `docs/features/profiles/SPEC.md`, crear `docs/features/profiles/PLAN.md` y `docs/features/profiles/TASKS.md`.
- `[x]` **TASK-02:** Crear y cambiar a la rama de Git `feature/preparation-profiles-us01`.
- `[x]` **TASK-03:** Añadir dependencias de Room, Koin y Navigation 3 en `gradle/libs.versions.toml` y `app/build.gradle.kts`.
- `[x]` **TASK-04:** Implementar la capa Domain (`PreparationProfile.kt`, `PreparationEvent.kt`, `PreparationProfileRepository.kt`).
- `[x]` **TASK-05:** Implementar la capa Data con Room (`ProfileEntity.kt`, `EventEntity.kt`, `ProfileDao.kt`, `CompasDatabase.kt`, `PreparationProfileRepositoryImpl.kt`).
- `[x]` **TASK-06:** Implementar la capa DI y Navegación (`AppModule.kt`, `CompasApplication.kt`, `NavGraph.kt`).
- `[x]` **TASK-07:** Implementar la capa UI (`HomeScreen.kt` con 3 estados, `ProfileCard.kt` con Swipe a la derecha/izquierda, `ProfileEditorScreen.kt`, `HomeViewModel.kt`).
- `[x]` **TASK-08:** Ejecutar pruebas unitarias (`:app:testDebugUnitTest`) y verificación de compilación (`:app:assembleDebug`).
