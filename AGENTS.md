# WarJen Barbershop — Agent Execution Rules

Follow `ARCHITECTURE.md` strictly for all layers, package boundaries, MVVM/UDF state, concurrency, and security rules.

## 1. Execution & Grounding Discipline
* **Verify by reading first:** Before creating or modifying any file, inspect existing imports, `gradle/libs.versions.toml`, constructors, and `domain/model/` types. Never guess library versions, method signatures, or package names.
* **Pin dependencies:** Only use libraries and versions declared in `gradle/libs.versions.toml`. Do not add unrequested dependencies.
* **No unrequested builds:** Do NOT run Gradle builds, tests, or launch emulators unless explicitly asked.
* **Zero speculative boilerplate:** Only create `core/`, `domain/`, `data/`, and `feature/` files required for the active task. Never scaffold empty placeholder folders or unused abstractions.
* **Reuse first:** Check `core/designsystem/` and `domain/query/` before creating new components or helper functions.
* **Keep diffs focused:** Make small, targeted edits without touching unrelated features or adding redundant comments.
* **200-line file cap:** Keep every source file under **200 lines of code**. Split larger screens into small, focused private or internal composables.
* **UI early returns:** Sub-screens, loading states, and full-screen overlays must return early before composing the parent `Scaffold`.

## 2. UI Copy & Tone Rule
* **Plain, everyday English only:** All user-facing UI text, labels, placeholders, and error messages must be clear and approachable (e.g., *Customer*, *Booking*, *Appointment*, *Barber*, *Service*, *Password*, *Book Now*).
* **Banned UI words:** Never use *"Patron"*, *"Atelier"*, *"Ritual"*, *"Master Artisan"*, *"Ledger"*, *"Passcode"*, or *"Guest Pass"* in UI copy or string resources.

## 3. Responsive & Tablet-Adaptive UI
* **Adaptive layouts:** Every screen must adjust cleanly across phones, foldables, and tablets (portrait and landscape). Use `BoxWithConstraints` or window-size breakpoints (`< 600.dp` compact, `600.dp..839.dp` medium, `>= 840.dp` expanded) to constrain form/card widths (`widthIn(max = 460.dp)`), switch to two-pane layouts on wide tablet screens where appropriate, and ensure vertical scrolling with `imePadding()` and `systemBarsPadding()`.
