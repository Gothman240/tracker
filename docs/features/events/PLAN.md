# PLAN: Creación y Configuración de Eventos de Preparación (US03)

**SPEC de referencia:** [docs/features/events/SPEC.md](file:///home/goth/Proyectos_Android/Compas/docs/features/events/SPEC.md)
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
| `CompasDatabase.kt` | `app/src/main/java/com/example/compas/data/local/CompasDatabase.kt` | Base de datos Room principal (v2 actual). |
| `EventEntity.kt` | `app/src/main/java/com/example/compas/data/local/entity/EventEntity.kt` | Entidad Room para eventos individuales. |
| `CompasInput.kt` | `app/src/main/java/com/example/compas/ui/components/CompasInput.kt` | Componente `CompasOutlinedTextField`. |
| `CompasScrollField.kt` | `app/src/main/java/com/example/compas/ui/components/CompasScrollField.kt` | Componente `CompasMinuteScrollField`. |
| Iconos vectores | `app/src/main/res/drawable/` | `ic_revolver.xml`, `ic_dar_vuelta.xml`, `ic_revisar.xml`, `ic_custom.xml`, `ic_keyboard.xml`, `ic_swipe_vertical.xml`. |

## Solución propuesta

Implementación modular por capas:
1. **Data:**
   - Crear entidad `CustomActionEntity` en `data/local/entity/` para guardar acciones personalizadas de usuario.
   - Crear `CustomActionDao` en `data/local/dao/` con consultas para leer, insertar y borrar acciones personalizadas.
   - Incrementar versión de `CompasDatabase` a v3.
   - Crear `CustomActionRepositoryImpl` y contrato `CustomActionRepository` en `domain/repository/`.
2. **UI Components (`ui/components/`):**
   - `CompasActionChip.kt`: Chip de acción scrolleable con animación de icono a tilde al seleccionar, soporte para clic y pulsación larga (háptica). Incluye `@Preview`.
   - `CompasConfirmationDialog.kt`: Diálogo modal de confirmación reusable M3 para la eliminación de acciones personalizadas. Incluye `@Preview`.
3. **UI Screens & ViewModels (`ui/screens/`):**
   - `EventEditorScreen.kt`: Pantalla completa de creación/edición de eventos basada en los wireframes `estado_1.png` y `estado_2.png`. Incluye `@Preview`.
   - `EventEditorViewModel.kt`: ViewModel para la gestión de estados, carga de acciones personalizadas de Room, validación de campos y limitación de minutos.
4. **Navegación & DI:**
   - Añadir `EventEditorRoute` en `NavRoutes.kt`.
   - Configurar la ruta de pantalla completa en `NavigationWrapper.kt`.
   - Registrar la nueva entidad, DAO, repositorio y ViewModel en Koin (`AppModule.kt`).

## Módulos y componentes afectados

| Componente o ruta | Acción | Cambio y responsabilidad | Requisito relacionado |
| --- | --- | --- | --- |
| `data/local/entity/CustomActionEntity.kt` | Crear | Entidad Room para acciones personalizadas. | RF-04, RF-05 |
| `data/local/dao/CustomActionDao.kt` | Crear | DAO para operaciones CRUD de acciones personalizadas. | RF-04, RF-05 |
| `data/local/CompasDatabase.kt` | Modificar | Registrar `CustomActionEntity` y actualizar versión a 3. | RF-04 |
| `domain/repository/CustomActionRepository.kt` | Crear | Contrato de dominio para acciones personalizadas. | RF-04, RF-05 |
| `data/repository/CustomActionRepositoryImpl.kt` | Crear | Implementación del repositorio de acciones personalizadas. | RF-04, RF-05 |
| `ui/components/CompasActionChip.kt` | Crear | Componente de chip reutilizable con transformación icono -> tilde y háptica. | RF-01, RF-02, RF-05, RF-09 |
| `ui/components/CompasConfirmationDialog.kt` | Crear | Diálogo reutilizable M3 para confirmación de borrado. | RF-05, RF-09 |
| `ui/screens/EventEditorScreen.kt` | Crear | Pantalla completa de edición de eventos. | RF-01, RF-03, RF-06, RF-07, RF-09 |
| `ui/screens/EventEditorViewModel.kt` | Crear | ViewModel para lógica de negocio y estado del formulario de eventos. | RF-03, RF-04, RF-05, RF-07 |
| `core/navigation/NavRoutes.kt` | Modificar | Definir la ruta `EventEditorRoute`. | RF-06 |
| `core/navigation/NavigationWrapper.kt` | Modificar | Conectar `EventEditorRoute` con `EventEditorScreen`. | RF-06 |
| `di/AppModule.kt` | Modificar | Registrar repositorios, DAO y ViewModel en Koin. | Infraestructura |

## Datos y contratos

- **Tabla Room `custom_actions`:** `id` (String PK), `title` (String), `iconType` (String), `isUserCreated` (Boolean).
- **Lista de Chips en UI:**
  - Presets predeterminados: "revolver", "dar vuelta", "revisar".
  - Presets guardados por el usuario desde Room: insertados a continuación.
  - Preset especial de personalización: "otro" (siempre ubicado al final).

## Estado, operaciones y errores

- **Estado de Pantalla (`EventEditorUiState`):**
  - `selectedAction`: Acción seleccionada actualmente.
  - `isCustomMode`: Boolean que indica si el chip "otro" está seleccionado para mostrar `estado_2.png`.
  - `customTitle`: Nombre ingresado manualmente cuando "otro" está activo.
  - `saveAsRecurring`: Estado del Switch de guardado recurrente.
  - `eventOffsetMinutes`: Minutos del evento acotados por la duración del perfil.
  - `showDeleteDialogFor`: Acción personalizada candidata a ser borrada tras pulsación larga.

## Dependencias y configuración

- **Compose Material 3 Expressive** & **Material Symbols**.
- **Room Persistence**, **Koin DI**, **Navigation 3**.
- **LocalHapticFeedback** para vibración al realizar pulsación larga.

## Estrategia de validación

| Criterio | Método y test existente o propuesto | Entorno y datos necesarios | Evidencia prevista |
| --- | --- | --- | --- |
| CA-01 · RF-01 & RF-02 | Test de UI / Preview | Tira de chips en `EventEditorScreen` | El chip "otro" se ubica al final y el icono cambia a tilde al seleccionar. |
| CA-02 · RF-03 | Test de UI / Preview | Selección del chip "otro" | Se despliega la tarjeta `estado_2.png`. |
| CA-03 · RF-04 & RF-05 | Test unitario de `EventEditorViewModel` | Base de datos Room en memoria | La acción personalizada se guarda en Room y se elimina tras confirmar el diálogo. |
| CA-04 · RF-06 | Test de Navegación | Trigger en `NavigationWrapper` | Abre `EventEditorScreen` en pantalla completa. |
| CA-05 · RF-07 | Test unitario de `EventEditorViewModel` | Perfil con 15 min | El minuto máximo no supera 15. |
| CA-06 · RF-09 | Inspección visual en IDE | Android Studio Previews | Previews en modo claro y oscuro para componentes y pantalla. |

**Comandos verificados para compilar y ejecutar tests:**
- `./gradlew :app:assembleDebug`
- `./gradlew :app:testDebugUnitTest`
- `./gradlew :app:lintDebug`

## Orden de implementación

1. **Documentación:** Finalizar `SPEC.md`, `PLAN.md` y `TASKS.md` en `docs/features/events/`.
2. **Data & Domain:** Crear `CustomActionEntity`, `CustomActionDao`, actualizar `CompasDatabase` (v3), `CustomActionRepository` y `CustomActionRepositoryImpl`.
3. **UI Components:** Crear `CompasActionChip.kt` (con animación icono -> tilde y háptica) y `CompasConfirmationDialog.kt`, con sus respetivas `@Preview`.
4. **UI Screen & ViewModel:** Crear `EventEditorScreen.kt` (con `@Preview`) y `EventEditorViewModel.kt`.
5. **Navegación & DI:** Actualizar `NavRoutes.kt`, `NavigationWrapper.kt` y `AppModule.kt`.
6. **Verificación:** Tests unitarios y comprobación de build.

## Riesgos y decisiones pendientes

- **Riesgos:** Ninguno identificado.
- **Decisiones pendientes:** Ninguna.
