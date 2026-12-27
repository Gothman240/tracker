# Shared element transitions in Jetpack Compose

Use this skill when a Compose UI needs a visual element to move or resize between two UI states, such as a list card expanding into a detail screen. Aim for stable, readable transitions that respect the app's navigation and layout structure.

The guidance below reflects the Android Developers talk [Advanced layout animations in Compose (Shared elements)](https://www.youtube.com/watch?v=PR6rz1QUkAM). Compose animation APIs evolve: before writing or changing code, check the project's Compose and Navigation versions and confirm current signatures and limitations in the [official shared element documentation](https://developer.android.com/develop/ui/compose/animation/shared-elements). Adapt examples to the APIs actually available in the project.

## Choose the right animation

- Use `Modifier.sharedElement` when the content is the same logical visual element in both states and should appear as one continuous element. Give both instances the same stable, unique key.
- Use `Modifier.sharedBounds` when the content differs between states but should transition through a common area. Both outgoing and incoming content can be visible during the transition, so provide suitable enter and exit behavior.
- Use ordinary Compose animation APIs such as `AnimatedVisibility`, `animate*AsState`, or `AnimatedContent` when there is no element that needs to travel between states.

For list content, include a stable item ID in the key. Avoid keys based on list position when items can move or be reordered.

## Set up shared transitions

1. Put a `SharedTransitionLayout` around the part of the UI whose content needs to share elements. Its position in the hierarchy determines the size and placement of the shared transition overlay.
2. Use a transition host that provides an `AnimatedVisibilityScope`, such as `AnimatedContent`, `AnimatedVisibility`, or a compatible `NavHost` setup.
3. Make both scopes available to the composables that declare shared elements. Pass them explicitly for small hierarchies; use a composition local when that avoids threading them through many unrelated layers.
4. Add matching `sharedElement` or `sharedBounds` modifiers to both state representations, using the same key and the visibility scope supplied by the host.
5. Test both directions, interrupted transitions, and navigation gestures supported by the app.

Keep the `SharedTransitionLayout` as low or high in the hierarchy as the visual design requires. Since its overlay draws over its content, its placement controls which surrounding UI can be covered.

## Keep layout motion stable with lookahead

Lookahead calculates destination bounds before the normal layout pass. The regular, or approach, pass then animates layouts toward those destinations. This prevents one item's changing intermediate size from continually shifting another item's target position.

Prefer lookahead-based bounds when targets depend on measurement, text, or sibling layout and are cumbersome to calculate manually. When diagnosing a restless animation, check whether each frame is recalculating the target from another element's animated intermediate size. A stable target from lookahead often resolves that feedback.

## Tune bounds and resizing

- Use the default scale-to-bounds behavior when preserving the content's aspect ratio is desirable and scaling is visually acceptable. It generally avoids repeatedly measuring the child during the animation.
- Use remeasure-to-bounds when the content should reflow or reshape as its constraints change, for example a container that must fill its changing shape. Expect child measurement and text wrapping to change during the transition.
- Select a custom bounds animation spec when the default motion does not fit the design. `boundsTransform` can define a spring or other spec based on initial and target bounds. Apply consistent behavior to both matched instances.
- Choose how the shared content reports its size to the parent based on the intended layout response. Reporting animated size lets parents resize and reposition siblings during motion; reporting target or placeholder size can keep surrounding layout more stable. Confirm the relevant current API and behavior in the project's Compose version.

## Handle overlay, z-order, and clipping

Shared content is drawn in an overlay during the transition so it can move outside its original parent's clip, remain opaque despite parent fades, and draw above ordinary sibling content. This has consequences:

- Non-shared UI such as a bottom bar may be covered. If it must remain above shared content, render it in the shared transition overlay using the current overlay API and an intentional z-order. Animate it out of the way with the same screen transition when that improves the experience.
- Content moved to the overlay can lose clipping inherited from its original parent. Declare the intended overlay clip explicitly. If the shape changes between states, animate the clip shape in sync with the visibility transition.
- Overlay coverage depends on where `SharedTransitionLayout` sits. Adjust its hierarchy if the overlay should cover only part of a screen or must layer relative to floating controls.

## Modifier ordering and text layout

Modifier order changes which drawing and layout effects are included in the shared transition. Put padding, borders, clipping, and other modifiers on the intended side of the shared modifier, and keep the order equivalent on both matched instances. If bounds do not line up, inspect modifier order first.

When text inside a shared container reflows distractingly as the container resizes, consider the current `skipToLookaheadSize` API on the text. It lets the text use its destination size instead of each intermediate animated size. Use only when that behavior suits the design; intermediate reflow can be intentional.

## Predictive back and navigation

For shared transitions during predictive back, confirm that the project's Navigation Compose version and manifest configuration support the behavior. A `NavHost` can supply the visibility scope; custom navigation may require a seekable transition state and predictive-back handling. Follow the current Android guidance rather than assuming a setup from an older project is still sufficient.

## Debugging checklist

When a transition looks wrong, inspect these causes in order:

1. Are both counterparts composed in the same `SharedTransitionLayout` scope, with the same key and compatible visibility scopes?
2. Does the key identify the same logical item in both states?
3. Is the selected API appropriate: same visual content (`sharedElement`) or different content in a shared region (`sharedBounds`)?
4. Are modifier order, padding, constraints, and clipping equivalent where needed?
5. Is the resize mode causing unwanted scaling, remeasurement, or text reflow?
6. Is overlay placement or z-order making the element cover a bar, button, or background unexpectedly?
7. Is a parent's animated size feeding back into another element's target? Use lookahead-derived stable bounds where appropriate.
8. Are exit/enter transitions and the shared bounds motion coordinated by the same parent transition?

Prefer the smallest change that fixes the observed behavior. Do not add shared transitions to unrelated elements just for visual uniformity.
