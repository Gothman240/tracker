# SPEC: Home de Compás y Perfiles de Preparación (US01)

**Estado:** Aprobada <!-- Borrador | En revisión | Aprobada -->

<!-- PARA LA PERSONA
Copia esta plantilla como SPEC.md en una carpeta de la funcionalidad.
Pide al agente que la complete contigo usando MOBILE_GUIDELINES.md.
SPEC.md define qué debe cumplirse; PLAN.md desarrolla cómo implementarlo;
TASKS.md organiza los pasos de ejecución.
-->

<!-- PARA EL AGENTE
- Lee las instrucciones del proyecto y MOBILE_GUIDELINES.md. Inspecciona el
  repositorio para comprobar el comportamiento actual. Si falta la guía, pide su ubicación.
- Completa esta spec con la persona: investiga lo comprobable y consulta las
  decisiones pendientes. Haz pocas preguntas por vez y actualiza las respuestas.
- No inventes requisitos ni exclusiones. Distingue propuestas de decisiones
  confirmadas y marca como PENDIENTE lo que aún no esté resuelto.
- Aplica las consideraciones mobile relevantes sin ampliar el alcance automáticamente.
- No incluyas diseño de clases, tablas, componentes, archivos o algoritmos:
  esos detalles pertenecen a PLAN.md. Sí registra restricciones explícitas del pedido.
- Mantén el documento breve y proporcional a la funcionalidad. Conserva los comentarios.
- Un documento completo no está aprobado automáticamente. Solicita aprobación
  antes de marcarlo como Aprobada. No implementes durante esta etapa.
-->

## Qué construimos y para quién

La pantalla principal (Home) de Compás y el sistema de administración de perfiles de preparación reutilizables para personas que cocinan habitualmente. Permite gestionar preparaciones con tiempos estimados y recordatorios, visualizar la Home en tres estados según la información almacenada y las sesiones activas, e interactuar mediante gestos táctiles e intuitivos (Swipe a la derecha para editar, Swipe a la izquierda para eliminar).

## Situación actual

La aplicación cuenta con componentes visuales base en Jetpack Compose y el tema Stitch (Material 3 Expressive), pero requiere la implementación de los 3 estados de la Home, persistencia con Room, inyección con Koin y navegación con Navigation 3.

## Dentro del alcance

- **RF-01 (Crear perfil):** El usuario puede crear un perfil de preparación asignándole nombre, duración total estimada y eventos/recordatorios individuales (prioridad, offset, tipo de acción).
- **RF-02 (Estados de la Home):** La pantalla de inicio (Home) conmuta dinámicamente entre tres estados visuales:
  1. **Estado Vacío:** Cuando Room no tiene preparaciones. Muestra marca, ilustración geométrica de temporizador, título «Tu cocina, a tu ritmo», texto explicativo y botón «Crear primera preparación» (sin FAB ni tarjetas).
  2. **Mis Preparaciones (Sin sesión activa):** Cuando existen preparaciones guardadas y no hay sesión activa. Muestra encabezado editorial «Mis preparaciones», `LazyColumn` con tarjetas asimétricas reutilizables (nombre, duración, cantidad de eventos, botón Play) y FAB compacto asimétrico `+` («Nueva preparación») abajo a la derecha.
  3. **Mis Preparaciones (Con sesión activa):** Muestra arriba la tarjeta protagonista de la sesión activa («En curso», tiempo restante, nombre, próximo evento y botón «Volver»). Debajo muestra la sección «Guardadas» con la tarjeta de la sesión activa destacada en borde violeta terciario y punto lima.
- **RF-03 (Acciones por Gestos Swipe):**
  - **Swipe a la derecha:** Inicia la acción de **Editar** la preparación.
  - **Swipe a la izquierda:** Inicia la acción de **Eliminar** la preparación.
- **RF-04 (Inmutabilidad de Sesión):** Iniciar una sesión clona un snapshot independiente de la preparación; editar o eliminar el perfil no altera la sesión activa.

## Fuera de alcance

- Control directo de electrodomésticos de cocina.
- Garantizar la seguridad alimentaria o el estado de cocción de los alimentos.
- Gestión de sesiones compuestas por múltiples preparaciones simultáneas.

## Flujo de usuario

1. El usuario abre la app. Si no hay preparaciones en Room, se presenta la Home en **Estado Vacío**.
2. Al tocar «Crear primera preparación» (o el FAB `+` cuando ya existen preparaciones), se navega al editor.
3. El usuario completa nombre, duración y eventos y presiona "Guardar".
4. La Home cambia al estado **Mis Preparaciones (Sin sesión activa)** mostrando la lista en un `LazyColumn`.
5. Al realizar **Swipe a la derecha** en una tarjeta, se navega al editor para modificar el perfil.
6. Al realizar **Swipe a la izquierda** en una tarjeta, se elimina el perfil previa confirmación.
7. Al tocar **Play** en una tarjeta, se inicia la sesión activa y la Home pasa al estado **Mis Preparaciones (Con sesión activa)**.

## Datos y reglas de negocio

- **Nombre del perfil:** Texto obligatorio.
- **Duración estimada:** Entero positivo en minutos.
- **Eventos:** Título, offset en minutos, prioridad (Baja, Media, Alta), tipo de acción (Revolver, Dar vuelta, Cambiar fuego, Agregar ingrediente, Personalizada).
- **Snapshot de Sesión:** Inviolabilidad del estado de sesión activa frente a modificaciones en el perfil origen.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Muestra indicador de carga M3 Expressive. |
| Sin datos | Muestra el Estado Vacío con ilustración, título «Tu cocina, a tu ritmo» y botón sin FAB. |
| Entrada inválida | Mensajes de validación en el formulario de edición. |
| Error | Feedback mediante Snackbar/Text M3 y posibilidad de reintentar. |
| Sin conexión | No aplica; funcionalidad 100% offline. |
| Cancelar o volver atrás | Descarta cambios no guardados previa confirmación. |
| Pasar a segundo plano y regresar | Mantiene el estado de la UI y del formulario con `ViewModel` y `SavedStateHandle`. |
| Recrear la pantalla | Mantiene inalterados los datos y la posición de scroll en la lista. |
| Reabrir app | Carga los perfiles reales desde Room. |

## Restricciones del pedido

- **Clean Architecture:** Estructura modular por capas (`domain`, `data`, `di`, `core`, `feature/profiles`).
- **Persistencia:** Base de datos **Room**.
- **Inyección de Dependencias:** **Koin**.
- **Navegación:** **Navigation 3**.
- **Sistema de diseño:** Material 3 Expressive + Tema Stitch.

## Criterios de aceptación

- **CA-01 · RF-01:** Dado que no existen preparaciones, cuando Room termina de cargar, entonces la Home muestra el Estado Vacío con el botón «Crear primera preparación» y sin FAB.
- **CA-02 · RF-02:** Dado que existen preparaciones guardadas y no hay sesión activa, cuando el usuario está en la Home, entonces se muestra la lista en `LazyColumn` y el FAB `+` abajo a la derecha con suficiente espacio inferior.
- **CA-03 · RF-02:** Dado que se inicia una sesión activa, cuando el usuario ve la Home, entonces se muestra la tarjeta protagonista en la parte superior y la tarjeta guardada vinculada con borde violeta terciario y punto lima.
- **CA-04 · RF-03:** Dado que el usuario realiza Swipe a la derecha en una tarjeta, entonces se abre la pantalla de edición; si realiza Swipe a la izquierda, se elimina la preparación de Room.

## Escenarios de verificación

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Abrir app sin datos en Room. | Se observa el Estado Vacío. |
| CA-02 | Guardar 1 o más preparaciones en Room. | Se muestra la lista y el FAB. |
| CA-03 | Tocar Play en una preparación. | Se muestra la tarjeta protagonista activa y la destacada en la sección guardadas. |
| CA-04 | Deslizar una tarjeta a la derecha/izquierda. | Se dispara la edición (derecha) o la eliminación (izquierda). |

## Decisiones pendientes

- Ninguna.
