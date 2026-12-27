# AGENTS.md

Guía para agentes de programación. Las rutas son relativas a la raíz del repositorio.

## Required reading

Before planning, reviewing, or modifying this project, read
[COMPOSE_SHARED_ELEMENTS_TRANSITION.md](docs/COMPOSE_SHARED_ELEMENTS_TRANSITION.md),
[docs/GENERIC_RULES.md](docs/GENERIC_RULES.md) and
[docs/MOBILE_GUIDELINES.md](docs/MOBILE_GUIDELINES.md) in full and apply them alongside
this file.

GENERIC_RULES.md contains reusable working rules, and MOBILE_GUIDELINES.md ensures correct mobile patterns (lifecycle, sensors, permissions, battery/performance). Neither file overrides the user's explicit instructions or the agent's higher-priority instructions.
## Required reading

Before planning, reviewing, or modifying this project, read
[docs/GENERIC_RULES.md](docs/GENERIC_RULES.md) in full and apply it alongside
this file. The link is an explicit reading requirement; do not assume your
tool automatically imports linked Markdown files.

GENERIC_RULES.md contains reusable working rules. This file adds the project's
Android conventions and spec-driven workflow. For repository conventions,
project-specific rules refine the generic defaults. Neither file overrides
the user's explicit instructions or the agent's higher-priority instructions.
If documents conflict in a way that affects behavior or scope, clarify the
conflict before implementing the affected part.
## Project

- **Name:** Pending. The application name has not been defined yet.
- **Description:** Android application that helps users manage the timing of their usual cooking preparations. Users create reusable preparation profiles, define their estimated duration and individual reminders, and run sessions that notify them when an action is due.
- **Intended users:** People who already know how they prepare their usual meals and want help keeping track of cooking times and actions without constantly checking a clock.
- **Portfolio goal:** Demonstrate practical Android development skills, Kotlin, Jetpack Compose, Material 3 Expressive, local persistence with Room, notification management, Android lifecycle handling, background scheduling, and testing.
- **Scope:** First release focuses on creating and managing preparation profiles, running individual sessions, tracking events, handling notifications and reminders, adjusting event times, and pausing, resuming, or ending sessions.
- **Explicit exclusions:** The application is not a recipe platform, does not determine whether food is cooked or safe to eat, does not control kitchen appliances, and does not guarantee food safety. Coordinated sessions for multiple preparations, history, statistics, and other advanced features are outside the initial MVP unless explicitly approved.
- **Modules:** Start with a single Android application module unless repository complexity or an approved technical plan justifies a different structure. Organize code by feature and responsibility rather than creating modules without a concrete need.
- **Existing reference:** The project's approved feature specifications and plans are the source of truth. Do not assume an existing feature implementation is a valid reference without reviewing it.

### Product terminology

Use these terms consistently:

- **Preparation profile:** Reusable configuration containing a name, estimated total duration, and individually configured reminder events.
- **Event:** An action the user wants to be reminded about, such as stirring or turning food. Each event has its own scheduled time, priority, and completion state.
- **Session:** An active execution of a preparation profile. A session owns a snapshot of the profile configuration and its own event states and timing adjustments.
- **Main notification:** Persistent notification representing the active session and its next pending event.
- **Follow-up notification:** Secondary reminder generated when an event has not received an interaction.
- **Snooze / postpone:** Delays a specific event without changing the preparation's estimated end time.
- **Extend preparation:** Changes the estimated end time of the active session. This is distinct from postponing an event.

Do not use these terms interchangeably.

## Commands

Run commands from the repository root using the Gradle wrapper.

```bash
./gradlew :app:assembleDebug
./gradlew :app:test
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:lintDebug

# Run one local test class; replace SomeTest with an existing class
./gradlew :app:testDebugUnitTest --tests "your.package.SomeTest"
```

The expected application module is `:app`. Verify the actual Gradle module names and available tasks before running commands. If the repository structure changes, adapt the commands accordingly.

Local tests should live in `app/src/test`; instrumented tests should live in `app/src/androidTest`, unless the project establishes another convention.

Do not introduce ktlint, detekt, or another quality tool as an unrelated change. First inspect the existing project configuration.

For code changes, run:

- `:app:assembleDebug`
- `:app:testDebugUnitTest`
- `:app:lintDebug`

Run relevant instrumented tests and manual device/emulator checks when acceptance criteria require Android system behavior, especially notifications, background execution, permissions, lifecycle, and scheduling.

For documentation-only changes, verify content and references without requiring an Android build.

Report any checks that could not run and the reason.

## Spec-driven workflow

### Reference documents

Each template carries its own instructions for the agent, its section structure, and its identifier scheme. Read the template in full and follow it; this file does not restate its content and must not contradict it.

- `docs/SPEC_TEMPLATE.md`: copy to the feature's `SPEC.md` when creating or updating a specification. It owns the spec's sections, its `RF-` requirement and `CA-` acceptance-criteria identifiers, and its approval states.
- `docs/PLAN_TEMPLATE.md`: copy to the feature's `PLAN.md` once the specification is approved. It owns the plan's sections and approval states. Reference requirements and criteria by their spec identifiers.
- `docs/MOBILE_GUIDELINES.md`: consult when writing or reviewing requirements, acceptance criteria, the technical plan, and mobile validation. Consider lifecycle, state retention, connectivity, persistence, UI states, navigation and interruptions, forms, screen adaptation, accessibility, permissions, performance, background work, privacy, and internationalization. Apply only relevant items; clarify undefined product behavior instead of inventing it.

Preserve each template's structure and its embedded comments in the copy. Do not rewrite the shared templates for an individual feature.

### Feature documents

Keep each feature's documents together:

- `docs/features/<feature-name>/SPEC.md`
- `docs/features/<feature-name>/PLAN.md`
- `docs/features/<feature-name>/TASKS.md`

Use an existing feature directory when continuing its work.

### Sequence

Each stage is gated by the previous document's state. A document is only `Aprobada`/`Aprobado` when the user says so: a complete document is not an approved one, and the agent never changes that state on its own.

1. **Specification:** complete `SPEC.md` from `docs/SPEC_TEMPLATE.md`, collaboratively and section by section, following the template's own instructions. Do not start the plan until the user approves the spec.
2. **Plan:** write `PLAN.md` from `docs/PLAN_TEMPLATE.md` for the approved specification, following the template's own instructions. Additionally, record whether subagents are needed and their bounded responsibilities; do not assume delegation is required or available. Do not start tasks until the user approves the plan.
3. **Tasks:** derive `TASKS.md` from the approved plan. There is no shared template for it, so this file defines it: small, ordered, verifiable checkboxes, each with an identifier, objective, scope, dependencies, the spec criteria it resolves, and its validation method. Keep tasks concise enough to execute and detailed enough to determine when they are done.
4. **Implementation:** execute the tasks within the agreed scope, preserving the architecture below. Authorization to implement must be explicit; it is not implied by the documents' state. Update task status as work progresses.
5. **Validation:** verify acceptance criteria with appropriate evidence and record the result in `TASKS.md`, including any outstanding checks.

Do not treat a filled template as resolution of unanswered questions. Ask about missing product decisions that affect behavior; resolve routine technical details from the code and established conventions. Do not ask for renewed permission for steps the user has already authorized.

If implementation reveals a requirement gap or contradiction, clarify the affected behavior and update the relevant documents before continuing that part. Keep the specification, plan, tasks, and resulting behavior consistent.

### Agent working behavior

- Work incrementally. Inspect the relevant code and documents before proposing changes.
- When asked to diagnose or review, do not modify files unless explicitly authorized.
- Do not implement multiple unrelated features in one task.
- Do not silently expand the agreed scope.
- Explain relevant trade-offs when a technical decision affects product behavior, reliability, maintainability, or Android compatibility.
- Prefer complete, coherent implementations over speculative abstractions.
- Do not add dependencies, services, permissions, or architectural layers without a concrete requirement.
- Do not replace an existing implementation merely because another approach is available.
- Keep the user informed about decisions that require product approval.

## Architecture

**Approach:** Native Android application using Kotlin, Jetpack Compose, Material 3 Expressive, Room, Koin for dependency injection, and Navigation 3 for navigation. The initial release is designed to work offline for its core functionality. The architecture should keep preparation profiles, active sessions, timing logic, persistence, and Android notification/scheduling mechanisms separated.

Start with a modular package structure inside the application module. Introduce additional Gradle modules only when justified by the approved technical plan.

| Path or module | Responsibility |
| --- | --- |
| `app/` | Android application entry point, application configuration, and dependency wiring. |
| `app/.../core/` | Shared infrastructure, common utilities, and reusable components. |
| `app/.../feature/profiles/` | Preparation profile creation, editing, listing, and deletion. |
| `app/.../feature/session/` | Active session screen, session controls, and event state presentation. |
| `app/.../domain/` | Business rules, entities, and use cases when separation is justified. |
| `app/.../data/` | Repositories, persistence, and mappings between storage and domain models. |
| `app/.../notifications/` | Notification creation, updates, actions, and cancellation. |
| `app/.../scheduling/` | Scheduling and restoration of timed events. |

The paths above describe proposed responsibilities, not mandatory packages. Adapt them to the actual repository and approved plan.

### Layer dependencies

- UI depends on domain-facing contracts and exposes state and user actions.
- Domain logic must not depend on Android UI classes or persistence implementations.
- Data implementations provide the contracts consumed by domain logic.
- Android-specific notification and scheduling mechanisms must not own the business rules for event completion, postponement, or session duration.
- Keep persistence models and Android framework types out of domain entities whenever practical.
- A session must preserve its own configuration snapshot. Editing a preparation profile must not silently modify an already running session.
- Repositories own data access and persistence coordination. UI components must not access Room directly.
- Keep time calculations and event state transitions testable independently of Android framework components.

### Dependency injection

**Selected framework: Koin.** Use Koin for dependency injection throughout the application.

- Use the Koin BOM and compatible Koin dependencies. Verify current versions and compatibility with the project's Kotlin and Gradle configuration before adding or updating dependencies.
- Use the Koin Compiler Plugin when compatible with the project. It provides compile-time validation of dependency definitions and constructor wiring.
- Keep dependency definitions organized into clear modules according to feature or responsibility.
- Define the application composition root explicitly and initialize Koin there.
- Prefer constructor injection for project-owned classes.
- Keep domain logic independent of Koin. Domain classes should receive their dependencies through constructors rather than locating them through the container.
- Avoid `KoinComponent` and service-locator patterns in domain and business logic.
- Match dependency lifetimes to their intended responsibilities. Avoid retaining session-specific state in application-wide singletons.
- Keep platform-specific dependencies and initialization separate from reusable definitions where appropriate.
- Do not assume that choosing Koin automatically makes the application Kotlin Multiplatform compatible. Any future KMP migration requires an explicit architectural plan.
- Validate the dependency graph and test module configuration when adding or changing dependencies.

### Navigation

**Selected framework: Navigation 3 for Jetpack Compose.**

- Use Navigation 3 as the application's navigation framework. Do not introduce a second navigation framework alongside it.
- Define navigation keys and destinations consistently, using type-safe representations where appropriate.
- Keep navigation state and back-stack management within the navigation layer.
- Keep navigation decisions out of domain logic and use cases.
- Pass only the information needed to identify a destination. Load persistent domain data through the appropriate ViewModel or repository rather than passing complex objects through navigation.
- Handle back navigation and restoration of navigation state deliberately.
- Keep feature-specific destinations organized so the navigation structure remains maintainable as the application grows.
- Follow the current Navigation 3 APIs and documentation. Verify dependency compatibility before introducing or updating navigation artifacts.

## Project-specific conventions

### Platform and SDK

Initial platform baseline:

- Language: Kotlin.
- UI: Jetpack Compose.
- Design system: Material 3 Expressive.
- Persistence: Room.
- Dependency injection: Koin.
- Navigation: Navigation 3.
- `minSdk`: 26 (Android 8.0).
- `targetSdk`: 36, subject to verification of Google Play requirements at publication time.
- `compileSdk`: 36 or higher, according to dependency and tooling compatibility.

Do not increase `minSdk` without explicit justification and approval. Do not confuse Material 3 Expressive or dynamic color availability with the application's minimum Android version.

Verify dependency compatibility and current Google Play requirements when preparing a release.

### UI state

- Use unidirectional data flow where appropriate.
- UI components render state and emit user actions; they should not own business rules.
- Use observable state mechanisms compatible with the selected architecture, such as `StateFlow`.
- Expose screen state through a clear UI state model.
- Represent loading, content, empty, and error states when relevant.
- Avoid duplicating the same source of truth across composables and ViewModels.
- Preserve user input and screen state appropriately across configuration changes and navigation.
- Use Material 3 Expressive components and theming consistently.
- Animations and transitions must communicate meaningful state changes; do not add motion only for decoration.

### Domain and timing rules

- Store estimated durations and scheduled event offsets in a consistent time unit. Prefer a single internal representation rather than mixing minutes, seconds, and milliseconds.
- Distinguish the estimated preparation end time from individual event times.
- Completing an event, postponing an event, extending a preparation, and modifying an event are separate operations.
- Postponing an event must not automatically extend the total preparation duration.
- Completed events must not be modified by later scheduling operations unless a new explicit product rule allows it.
- Event priority affects notification intensity, not event ordering or cooking importance.
- Do not infer whether food is cooked or safe to eat from elapsed time.

### Concurrency and errors

- Use Kotlin coroutines for asynchronous operations.
- Use structured concurrency and respect lifecycle-aware cancellation.
- Do not use blocking operations on the main thread.
- Handle failures explicitly and expose actionable error states where appropriate.
- Avoid swallowing exceptions or treating failed scheduling/persistence operations as successful.
- Keep timing calculations deterministic and independently testable.
- Avoid relying on a continuously running application process to maintain session state.

### Persistence

- Use Room for local application data.
- Profiles and active sessions must be persisted according to their lifecycle requirements.
- A running session must retain its own snapshot of the profile and its event states.
- Persist enough information to reconstruct active sessions after process death or device restart.
- Do not assume in-memory timers are sufficient to preserve a session.
- Database schema changes must include appropriate migrations and validation.

### Notifications and scheduling

Notifications and scheduling are core product behavior, not merely UI details.

- The main notification represents an active session and its next pending event.
- The main notification should remain ongoing during an active session and use a stable notification ID for updates.
- Updating the main notification should not unnecessarily repeat its alert. Use the appropriate Android notification behavior, such as `setOnlyAlertOnce(true)`, when applicable.
- The main notification provides the actions `Realizada` and `Todavía falta` for the displayed pending event.
- Completing an event from a notification must update its state, cancel associated pending follow-ups, and refresh the main notification.
- `Todavía falta` starts the postpone flow for that specific event.
- The postpone flow offers two configurable quick durations and a `Personalizar` action. The actual values and their configuration scope remain subject to product decisions.
- Postponing an event cancels its previous follow-ups and starts a new reminder cycle based on its new scheduled time.
- Follow-up reminders are scheduled relative to the initial event notification:
    - First follow-up: 1 minute after the initial reminder.
    - Second follow-up: 2 minutes after the initial reminder.
    - After the second follow-up, do not schedule further automatic follow-ups for that event.
- If both follow-ups are ignored, the event remains pending in the main notification.
- Dismissing a secondary follow-up notification counts as a detectable interaction: cancel remaining follow-ups, but do not mark the event as completed.
- The main notification must not rely on swipe dismissal as an interaction mechanism.
- Pausing a session must stop its logical time progression and prevent session reminders while paused.
- Resuming a session must restore its remaining time and recalculate pending events according to the approved behavior.
- Ending or cancelling a session must remove its main notification and cancel its scheduled reminders.
- Do not assume that Android will always deliver an alarm at an exact instant or that a notification will always be perceived by the user.
- Consider Android notification permission, notification channels, exact-alarm restrictions, Doze, reboot restoration, and manufacturer-specific behavior.
- Do not use WorkManager as a substitute for precise user-facing timers.
- Choose AlarmManager or another scheduling mechanism only after the technical plan evaluates the relevant Android restrictions and requirements.
- Do not introduce a foreground service solely to keep a timer alive without a justified requirement and approved design.
- Use explicit and secure PendingIntent mutability settings.
- Notification actions must be idempotent and safe against duplicate or stale interactions.
- Verify notification behavior on real devices or emulators with relevant Android versions.

### Theming

- Use Material 3 Expressive as the application's design system.
- Centralize color schemes, typography, shapes, and other theme definitions.
- Prefer theme-provided values over hardcoded colors, dimensions, or typography.
- Support light and dark themes where appropriate.
- Use dynamic color when available, without requiring it for the application's minimum SDK.
- Keep reusable visual components separate from feature-specific screens.
- Consider accessibility, contrast, touch target sizes, and readable typography.
- Use expressive shapes and motion deliberately, maintaining usability and consistency.

### Networking

The MVP's core functionality does not require network access.

- Do not add a networking client, backend, authentication, or remote synchronization without an approved product requirement.
- Keep local session execution independent of connectivity.
- If a future feature requires networking, document its purpose, failure behavior, data ownership, and offline behavior before implementation.

## Product decisions

The following table records confirmed MVP behavior. Detailed requirements and acceptance criteria must live in the corresponding feature specifications.

| Feature | Priority | Acceptance criteria |
| --- | --- | --- |
| Preparation profiles | MVP | User can create, edit, list, and delete reusable profiles containing a name, estimated total duration, and individually configured events. |
| Individual events | MVP | Each event has its own scheduled time, description, priority, and completion state. |
| Session creation | MVP | Starting a profile creates a session with an independent snapshot of its configuration. |
| Main notification | MVP | An active session has an ongoing notification showing its name and next pending event, with `Realizada` and `Todavía falta` actions. |
| Event completion | MVP | Completing an event updates its state, cancels its pending follow-ups, and updates the main notification. |
| Follow-up notifications | MVP | If an event receives no interaction, follow-ups occur at 1 and 2 minutes after its initial reminder. No further automatic follow-ups are generated after the second one. |
| Follow-up dismissal | MVP | Dismissing a secondary follow-up cancels remaining follow-ups but does not complete the event. |
| Postpone event | MVP | `Todavía falta` opens a notification with two quick-duration choices and a `Personalizar` action. Postponing affects only the selected event. |
| Event priority | MVP | Events support low, medium, and high priority. Priority affects notification intensity, subject to Android restrictions and user settings. |
| Pause and resume | MVP | User can pause and resume an active session from the application screen. Paused sessions do not advance their logical time or issue session reminders. |
| End or cancel session | MVP | User can explicitly end or cancel a session from the application screen, removing its main notification and pending reminders. |
| Estimated completion | MVP | When the estimated total duration is reached, the application communicates that the preparation should be ready, without claiming that food is cooked or safe. |

Do not interpret this table as authorization to implement. Follow the specification, plan, tasks, and explicit implementation authorization.

## Pending product decisions

The following behaviors are not yet fully defined. Do not invent answers during implementation.

- Whether quick postpone durations are global application preferences or configurable per preparation profile.
- The actual values for quick postpone durations.
- Whether follow-up notifications inherit event priority or have their own priority.
- How events that become overdue while a session is paused should behave after resuming.
- How pending events should behave when the estimated total preparation duration is extended.
- How to handle the main notification when a session is active but has no pending events.
- Whether estimated completion has its own follow-up sequence, and how it stops.
- Whether priority and reminder intensity can be changed during an active session and how existing scheduled reminders are updated.
- Whether session ending and session cancellation have different user-visible consequences.
- The final application name and visual identity.

Resolve product behavior in the feature specification before implementing any affected functionality.

## Risks and limitations

| Risk | Impact | Decision |
| --- | --- | --- |
| Android background execution restrictions | Scheduled reminders may be delayed or restricted. | Evaluate scheduling APIs and device behavior in the technical plan. Do not promise exact delivery. |
| Exact alarm permissions and restrictions | Some reminder scenarios may require additional user permission or may not be available. | Evaluate platform requirements before selecting the scheduling strategy. |
| Notification permission denied or channels disabled | Users may not receive visible or audible reminders. | Explain and handle permission and channel states; do not assume notifications are enabled. |
| Manufacturer-specific Android behavior | Notification presentation and delivery can differ between devices. | Validate on multiple Android versions and, when possible, different manufacturers. |
| Process death or device reboot | In-memory timers and state may be lost. | Persist session state and define restoration and rescheduling behavior. |
| Notification action duplication or stale events | An event could be completed or postponed more than once. | Make notification actions idempotent and validate the current session/event state before applying changes. |
| Estimated cooking duration is not a safety guarantee | Users could mistake the reminder for confirmation that food is ready. | Use cautious wording such as "debería estar lista" and make no food-safety claims. |
| Scope expansion | Advanced features may delay delivery of a reliable MVP. | Keep combined preparations, history, statistics, and other future ideas outside MVP unless explicitly approved. |

## Completion report

Summarize the implemented behavior, the affected feature documents, and the validation results. Link acceptance criteria to evidence in `TASKS.md`.

Clearly identify anything incomplete or unverified; do not present a test name, an unexecuted command, or "should work" as proof of success.