# TTRPG Companion — Contributor Guide

Central reference for all contributors (human or AI).
For project overview, repository structure, and tech stack, see [`README.md`](README.md).

## 1. Product Requirements

For feature specifications and product decisions, refer to the [Product Requirement Documents (PRDs)](docs/prd/). The overall project vision and role model are defined in [`prd-000`](docs/prd/prd-000-vision.md).

## 2. Project Guidelines and Conventions

The conventions live in the shared
[`cyrillrx/coding-conventions`](https://github.com/cyrillrx/coding-conventions) repository — the single
source of truth. The documents below are thin pointers to it; some add project-specific bindings
(marked _+ project_). Do not duplicate the shared rules here.

### Collaboration and Communication

- **Collaboration, Git & CI Conventions**: [`git-and-collaboration.md`](docs/conventions/git-and-collaboration.md) _(+ project)_
- **Documentation Conventions** (file naming, ruleset prefixes, Markdown tables): [`docs-conventions.md`](docs/conventions/docs-conventions.md) _(+ project)_
- **Documentation language**: All documentation, comments, commit messages, and PR descriptions must be written in English.
- **AI Co-authorship**: Do not add AI co-author tags (e.g. `Co-Authored-By: Claude`) to commits or pull requests.
- **AI/Agent rules**: All rules applying to AI agents must be written in this file (`AGENTS.md`). Agent-specific config files (e.g. `.claude/CLAUDE.md`) must only point to this file — never duplicate or extend rules there.
- **AI/Agent naming convention**: Commits and PRs related to AI agent configuration or rules must use the `docs(agents)` conventional-commit prefix (e.g. `docs(agents): add co-authorship rule`).

### Code Quality and Maintainability

- **General Coding Conventions**: [`coding-conventions.md`](docs/conventions/coding-conventions.md) _(pointer)_
- **Comments**: Follow §4 of the shared coding conventions — the default is *no comment*. Project addition: a short example of a formatting function's output is allowed (e.g. `// e.g. "Rogue/Wizard lv. 5"`).

### Technology-Specific Guidelines

- **Client Application (KMP/Compose Multiplatform) Conventions**:
    - [`kotlin-conventions.md`](docs/conventions/kotlin-conventions.md) _(pointer)_
    - [`compose-conventions.md`](docs/conventions/compose-conventions.md) _(+ project)_
- **Rust Backend Server Conventions**:
    - [`rust-conventions.md`](docs/conventions/rust-conventions.md) _(pointer)_
- **Go Backend Server Conventions**:
    - [`go-conventions.md`](docs/conventions/go-conventions.md) _(+ project)_
- **API Testing with Bruno Conventions**:
    - [`bruno-conventions.md`](docs/conventions/bruno-conventions.md) _(pointer)_

## 3. KMP Client — Commands

All commands run from the repository root, where the Gradle build lives:

```bash
./gradlew build                          # Build all targets
./gradlew :app:desktopApp:run            # Run on Desktop (JVM)
./gradlew :app:androidApp:installDebug   # Install on Android
./gradlew test                           # Run all tests
./gradlew jvmTest                        # Run JVM/Desktop tests only
./gradlew ktlintCheck                    # Check formatting
./gradlew ktlintFormat                   # Auto-fix formatting
./gradlew :ktlint-rules:test             # Test the custom ktlint rules
./gradlew :koverXmlReportJvmOnly         # Generate the aggregated report SonarCloud reads
```

ktlint is **strict** in every module that applies it (`ignoreFailures=false`), and the `CMP Client - ktlint` CI job fails the build on any violation. Run `ktlintFormat` before pushing. On top of the standard rules, the app modules run the project's own rule set, built by the `ktlint-rules` module (`cyrillrx:blank-line-after-block`).

### Coverage policy

Coverage is produced by `jvmTest` alone and reported to SonarCloud through Kover, in **one report aggregated at the root**: a type covered only by the tests of another module still counts as covered. The Kover exclusions live in the root `build.gradle.kts`; each module declares its own `sonar.coverage.exclusions` in its `sonar { }` block (`app/shared/ui/build.gradle.kts`, `app/shared/domain/build.gradle.kts`).

What is excluded, and why: composables, design tokens and route declarations (no UI test feeds Kover, so measuring them would count tests that are never collected), the Android and iOS source sets (`jvmTest` never compiles them, so no test can ever cover them), and generated code (Compose resource accessors, SQLDelight types), which Sonar does not index either.

**An exclusion has to be declared on both sides.** Kover decides what lands in the report; Sonar indexes the sources either way and reads a file's absence from the report as zero coverage. So anything excluded in `kover { }` needs its counterpart in `sonar.coverage.exclusions`, or the quality gate charges the new code for lines the project decided not to measure. Note the two use different vocabularies: Kover matches class names, Sonar matches file paths — a file holding both a composable and another class is only partly in the report.

The practical rule when writing code: **keep testable logic out of `presentation/component/`, `presentation/theme/`, `navigation/`, the `com.cyrillrx.rpg.app` package and any `*Screen.kt` file**. Kover counts per class, so a pure function sharing a file with a composable is excluded along with it; Sonar counts per file, so `*Screen.kt` drops even the classes Kover still measures. Either way the tests stop counting. Conversely, a composable belongs in one of those locations: a composable-only file elsewhere is measured, and charged at zero.

Where that logic goes instead: **`core/presentation/format`** for the shared formatters, or `{feature}/presentation` next to the other state holders when it is feature-specific. No exclusion pattern matches either. Extracting a top-level declaration takes a **new file**, not just a new function: every top-level declaration in `Foo.kt` compiles into a single `FooKt` facade, and the facade is what the Kover filter matches, so a pure function left behind in an excluded file stays excluded.

## 4. KMP Client — Project-specific patterns

> For full architecture (MVVM/UDF, state & event modeling, layer separation, Compose rules), see [`compose-conventions.md`](docs/conventions/compose-conventions.md).

### Module structure

The client lives under `app/`, in the same layout as `family-planner`. Two Gradle modules hold the app code:

**`app/shared/domain`**: Domain + Data layers. Pure Kotlin, no UI framework.
- `domain/`: entities, filters, and the contracts its callers use (repositories, file formats) with the errors and warnings they return
- `data/`: their implementations (JSON, RAM, SQLDelight)
- Platform-specific: `DatabaseDriverFactory` (Android/iOS/JVM SQLite drivers)

**`app/shared/ui`**: Presentation layer only. Ships to iOS as the `Shared` framework.
- `core/presentation/`: shared components, theme, navigation utilities
- `core/presentation/format/`: pure formatters, no Compose (see the coverage policy above)
- `{feature}/presentation/`: ViewModels, screens, routers per feature

`app/androidApp` and `app/desktopApp` are the application wrappers: entry point and platform wiring only, skipped by Sonar. `app/iosApp` is the Xcode project.

**`ktlint-rules`** is build tooling: the project's custom ktlint rules, outside the app and skipped by Sonar.

### Package structure

```
com.cyrillrx.rpg.core.presentation.format           # pure formatters, no Compose
com.cyrillrx.rpg.{feature}.domain     # entities, the contracts its callers use, their errors and warnings
com.cyrillrx.rpg.{feature}.data       # their implementations
com.cyrillrx.rpg.{feature}.presentation.viewmodel
com.cyrillrx.rpg.{feature}.presentation.component
com.cyrillrx.rpg.{feature}.presentation.navigation  # {Feature}Route, {Feature}Router
```

Active features: `home`, `campaign`, `spell`, `creature`, `magicalitem`, `character`, `usercollection`.

### Manual DI

No Hilt/Koin. `App()` is the composition root: it builds each repository once, with `remember`, so every entry shares the same instance, and passes it to the feature's `handle*Routes` extension. Each `entry<Route>` there builds its ViewModel through a `ViewModelFactory`. Routers are built from the back stack, in `App()` or inside the route function:

```kotlin
// In App():
val spellRepository = remember(fileReader) { JsonSpellRepository(fileReader) }
handleSpellRoutes(router = SpellRouterImpl(backStack), spellRepository = spellRepository, ...)

// In handleSpellRoutes(router, spellRepository, ...):
entry<SpellRoute.Compendium> {
    val viewModelFactory = SpellListViewModelFactory(spellRepository)
    val viewModel = viewModel<SpellListViewModel>(factory = viewModelFactory)
    SpellListScreen(viewModel, router, bottomSheetProvider)
}
```

### Navigation

`App.kt` is the `NavDisplay` root. The back stack is a `NavBackStack<NavKey>` created with `rememberNavBackStack(savedStateConfig, startKey)`. Each feature registers its routes via an `EntryProviderScope<NavKey>` extension function (`handleSpellRoutes`, `handleCampaignRoutes`, etc.) inside the `entryProvider { }` block. Routes are `@Serializable` data objects/classes implementing `NavKey`. A `SavedStateConfiguration` with polymorphic serializers for every route type is required for non-JVM targets (iOS): each feature exposes a `register*Routes()` extension on `PolymorphicModuleBuilder<NavKey>` for this purpose, all assembled in `app/NavSavedState.kt`. That module also declares a `defaultDeserializer` falling back to `MainRoute.Home`: routes serialize under their fully-qualified name, so moving one to another package would otherwise make an already-persisted back stack throw on restore instead of resetting. Complex objects are passed as serialized strings using `serialize()`/`deserialize()` helpers from the `Serializer.kt` utility in the `app/shared/domain` module.

### Router pattern

Each feature defines a `{Feature}Router` interface and a `{Feature}RouterImpl(backStack: NavBackStack<NavKey>)`. The interface is injected into ViewModels; the impl lives in the navigation layer. Navigation calls use `backStack.add(route)` to push and the `navigateUp()` extension from `core/navigation/NavExt.kt` to pop: it keeps the root entry. `onNavigateUpClicked` callbacks are wired directly from the route entry (not from the ViewModel). When calling `viewModel()` for shared ViewModel types (`UserCollectionsViewModel`, `CollectionDetailViewModel<T>`), always pass an explicit `key` to avoid ViewModel sharing across entries.

### Stateless composables

Every screen's stateless overload (see [`compose-conventions.md`](docs/conventions/compose-conventions.md)) gets light and dark preview variants via `AppThemePreview(darkTheme = false/true)`.

## 5. KMP Client — Design System

### Theme tokens

Always use constants from `core/presentation/theme/` instead of hardcoded values, except for the private colors below:

- **Spacing**: `spacingSmall` (4.dp), `spacingMedium` (8.dp), `spacingCommon` (16.dp), `spacingLarge` (32.dp) from `Dimen.kt`
- **Colors**: `MaterialTheme.colorScheme.*` for semantic colors; a color the scheme does not cover is a field of a semantic holder in `theme/` (`HealthColors`, `SpellSchoolColors`), or a `private val` in the only file that reads it, never a public raw value: one gets reused without its meaning, and unused ones pile up
- **Shapes**: `MaterialTheme.shapes.*`; default corner radius is 16.dp (defined in `Shape.kt`)
- **Typography**: `MaterialTheme.typography.*` (defined in `Type.kt`)

### Shared components

Before creating a new composable, check `core/presentation/component/` for existing ones:

- `SimpleTopBar` — top app bar with optional back button
- `SearchBar` / `SearchBarWithBack` — search input fields
- `Loader`, `ErrorLayout`, `EmptySearch` — standard state screens
- `OverflowMenu` — common interactive elements
- `MarkdownText` — cross-platform Markdown rendering (via `multiplatform-markdown-renderer-m3`)

### Rules

- Never hardcode dp values for spacing; use `Dimen.kt` constants
- Always use `MaterialTheme.colorScheme` for semantic color references (primary, surface, etc.)
- Reuse shared components before creating feature-specific alternatives
