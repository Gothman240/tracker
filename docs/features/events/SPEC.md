# SPEC: Creación y Configuración de Eventos de Preparación (US03)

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

Pantalla completa y componentes reutilizables para la creación y personalización de eventos/recordatorios individuales dentro de un perfil de preparación de cocina. Siempre se crea o selecciona primero el perfil y luego se configuran sus eventos asociados. Incluye una fila de chips con scroll horizontal para selección rápida de acciones ("revolver", "dar vuelta", "revisar", acciones personalizadas guardadas, y "otro" siempre al final), transformación visual de icono a tilde al seleccionar, borrado de acciones personalizadas mediante pulsación larga con vibración hática y diálogo de confirmación reutilizable, y la posibilidad de definir acciones personalizadas guardándolas en la base de datos local (Room) mediante un switch.

## Situación actual

La aplicación cuenta con entidades Room para `ProfileEntity` y `EventEntity`, y una pantalla básica de edición de perfiles. Sin embargo, falta la interfaz completa de creación de eventos en pantalla completa (`EventEditorScreen`) según los wireframes `@event` (`estado_1.png` y `estado_2.png`), la tira de chips de acciones rápidas reutilizables, el diálogo de confirmación reutilizable, y la persistencia de acciones personalizadas en Room.

## Dentro del alcance

- **RF-01 (Fila de chips de acciones rápidas con posición fija):** Fila con scroll horizontal que presenta chips con icono + nombre de acción preset ("revolver", "dar vuelta", "revisar", acciones personalizadas guardadas, y siempre al final el chip "otro").
- **RF-02 (Transformación visual del chip seleccionado):** Al presionar/seleccionar un chip, su icono cambia visualmente a una tilde de verificación (`ic_check` / tilde) y adopta el estilo activo del tema. Componente reutilizable en `ui/components/`.
- **RF-03 (Acción personalizada "Otro"):** Al seleccionar el chip "otro", se despliega la tarjeta de personalización (`estado_2.png`), permitiendo ingresar un nombre personalizado para el evento.
- **RF-04 (Guardado de acciones recurrentes en Room):** La tarjeta de personalización incluye un `Switch` que, al activarse, guarda la nueva acción personalizada en la base de datos local para que aparezca como opción reutilizable (insertándose antes del chip "otro") en futuras creaciones de eventos.
- **RF-05 (Borrado de acciones personalizadas por pulsación larga):** Las acciones personalizadas guardadas por el usuario pueden borrarse realizando una pulsación larga (long-click) sobre el chip, lo cual activa feedback háptico (vibración) y despliega un diálogo de confirmación reutilizable (`CompasConfirmationDialog`). Las acciones predeterminadas ("revolver", "dar vuelta", "revisar", "otro") no se pueden borrar.
- **RF-06 (Navegación en Pantalla Completa):** La creación/edición de eventos se presenta como una pantalla completa propia en Navigation 3 (`EventEditorScreen`), integrada en el flujo y la pila de navegación del editor de perfil.
- **RF-07 (Restricción de offset de evento):** El minuto programado para el evento se selecciona mediante `CompasMinuteScrollField` y no puede superar la duración total estimada del perfil de preparación asociado.
- **RF-08 (Persistencia relacional):** Los eventos creados quedan asociados al `profileId` correspondiente en Room (`events`).
- **RF-09 (Compose Previews obligatorias):** Todos los componentes visuales y pantallas creadas deben incluir sus respectivas funciones `@Preview` (en modo claro y oscuro).

## Fuera de alcance

- Programación de notificaciones push o alarmas en segundo plano (corresponde a la ejecución de sesión activa US02).
- Sincronización remota con servidor (funcionalidad 100% offline).
- Control de electrodomésticos o garantías de seguridad alimentaria.

## Flujo de usuario

1. El usuario está creando o editando un perfil de preparación en el editor.
2. Presiona "Agregar evento". La aplicación navega a la pantalla completa `EventEditorScreen`.
3. Se presenta la fila scrolleable de acciones rápidas ("revolver", "dar vuelta", "revisar", acciones personalizadas previas, y "otro" al final).
4. Si selecciona una acción preset (ej. "revolver"), el chip transforma su icono a una tilde y se completa el nombre automáticamente.
5. Si realiza pulsación larga sobre un chip personalizado previo, se activa la vibración háptica y se abre el diálogo reutilizable de confirmación para eliminar la acción de Room.
6. Si selecciona "otro", se expande la tarjeta de personalización (`estado_2.png`), donde el usuario escribe el nombre y opcionalmente activa el `Switch` para guardarla como acción recurrente.
7. El usuario ajusta el minuto del evento (limitado a la duración del perfil) usando el `CompasMinuteScrollField`.
8. Presiona "Guardar evento", volviendo a la pantalla del editor de perfil con el evento asociado en Room.

## Datos y reglas de negocio

- **Título del evento:** Texto obligatorio. En acciones preset se construye automáticamente; en "otro" lo ingresa el usuario.
- **Minuto (scheduledOffsetMinutes):** Entero mayor a 0 y menor o igual a `estimatedDurationMinutes` del perfil.
- **Acciones personalizadas guardarables (`custom_actions`):** Si el Switch está activo, la cadena personalizada se persiste en la tabla local `custom_actions` de Room.
- **Invariante de posición:** El chip "otro" siempre se ubica en la última posición de la tira horizontal. Las acciones personalizadas se insertan antes de "otro".
- **Borrado restringido:** Solo se pueden eliminar las acciones creadas por el usuario en `custom_actions`.

## Comportamiento mobile y casos alternativos

| Situación | Comportamiento esperado |
| --- | --- |
| Carga o acción en curso | Muestra feedback visual M3 Expressive. |
| Sin datos de acciones personalizadas | Muestra solo las acciones preset por defecto ("revolver", "dar vuelta", "revisar", y al final "otro"). |
| Entrada inválida | Si el título en "otro" está vacío, marca error en el campo de texto. |
| Pulsación larga en chip | Vibración háptica + Diálogo de confirmación reutilizable para eliminar acción personalizada. |
| Cancelar o volver atrás | Descarta la configuración del evento previa confirmación si hay datos ingresados. |
| Pasar a segundo plano y regresar | Preserva la selección de chip, los textos ingresados y el estado del Switch mediante `ViewModel` / `SavedStateHandle`. |
| Recrear la pantalla | Mantiene inalterados los datos ingresados en el formulario de evento. |
| Reabrir app | Carga las acciones personalizadas guardadas desde Room. |

## Restricciones del pedido

- **Sistema de Diseño:** Material 3 Expressive + Tema Stitch (`CompasTheme`, `MaterialExpressiveTheme`).
- **Iconografía:** Usar los vectores ya existentes (`ic_revolver.xml`, `ic_dar_vuelta.xml`, `ic_revisar.xml`, `ic_custom.xml`).
- **Componentes reutilizables:** 
  1. Chip scrolleable de acción con animación de icono a tilde en `ui/components/`.
  2. Diálogo de confirmación `CompasConfirmationDialog` en `ui/components/`.
  3. Tarjeta deslizable reutilizable `CompasSwipeableCard` en `ui/components/` con `shape` configurable para perfiles y eventos (soporta swipe para editar y eliminar con confirmación).
- **Integración en `ProfileEditorScreen`:** Gestión de eventos configurados con visualización en lista mediante `CompasSwipeableCard`, botón `+ evento` (`modifier.heightIn(min = ButtonDefaults.ExtraSmallContainerHeight)`) en la cabecera cuando existen eventos, y edición o borrado con diálogo de confirmación.
- **Creación en simultáneo (Draft State):** Permite configurar el perfil nuevo (nombre y duración) y añadir/editar/eliminar múltiples eventos temporalmente en memoria, persistiendo el perfil junto con todos sus eventos en Room de forma atómica al pulsar el botón final ("Crear perfil" / "Guardar cambios").
- **Edición de Eventos:** Al deslizar o seleccionar un evento existente para editar, `EventEditorScreen` precarga la información del evento, muestra el botón de acción como **"Actualizar"** y actualiza el evento en lugar de duplicarlo.
- **Previews:** `@Preview` obligatoria en cada componente y pantalla creada.
- **Persistencia:** Base de datos Room (`profiles`, `events`, `custom_actions`).

## Criterios de aceptación

- **CA-01 · RF-01 & RF-02:** Dado que el usuario está en `EventEditorScreen`, cuando observa la tira de chips, entonces el chip "otro" se ubica al final y al presionar cualquier chip su icono se transforma en una tilde.
- **CA-02 · RF-03:** Dado que el usuario selecciona el chip "otro", cuando se activa, entonces se despliega la tarjeta `estado_2.png` con el campo de texto y el Switch de guardado recurrente.
- **CA-03 · RF-04 & RF-05:** Dado que el usuario guarda una acción personalizada con el Switch activo, cuando vuelve a crear un evento, entonces la nueva acción aparece antes del chip "otro" y puede eliminarse realizando pulsación larga con vibración y diálogo de confirmación.
- **CA-04 · RF-06:** Dado que el usuario presiona "Agregar evento" en el editor, cuando navega, se abre la pantalla completa `EventEditorScreen` en Navigation 3.
- **CA-05 · RF-07:** Dado que la preparación dura N minutos, cuando el usuario ajusta el minuto del evento, el valor máximo permitido es N.
- **CA-06 · RF-09:** Dado que se crea una nueva pantalla o componente, cuando se inspecciona en Android Studio, entonces incluye sus funciones `@Preview` en modo claro y oscuro.

## Escenarios de verificación

| Criterio | Condiciones y pasos | Resultado esperado |
| --- | --- | --- |
| CA-01 | Abrir `EventEditorScreen` y presionar "revolver". | El chip "otro" está al final; "revolver" se marca activo y su icono cambia a tilde. |
| CA-02 | Seleccionar chip "otro". | Se despliega la tarjeta `estado_2.png`. |
| CA-03 | Guardar "Bajar fuego" con Switch activo; luego hacer pulsación larga sobre "Bajar fuego". | El chip "Bajar fuego" aparece antes de "otro"; la pulsación larga vibra y despliega el diálogo de confirmación para eliminarlo. |
| CA-04 | Presionar "Agregar evento" en el editor. | Navega a pantalla completa `EventEditorScreen`. |
| CA-05 | Crear perfil de 15 min y ajustar minuto de evento. | El selector no permite superar los 15 min. |
| CA-06 | Revisar código de componentes y pantallas. | Todas cuentan con sus `@Preview`. |

## Decisiones pendientes

- Ninguna.
