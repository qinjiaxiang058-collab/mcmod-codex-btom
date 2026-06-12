# Codex Project Instructions

This project is a Minecraft Java mod project. It includes Blockbench models, art assets, resource JSON files, registration code, client-side rendering code, and Gradle build configuration.

Project goal: create models and animations with Blockbench, then integrate them correctly into a Minecraft mod.

Default assumptions:

* Minecraft version:

  * Primary target version: `1.21.1`
  * Synchronized compatibility version: `26.1.2`
* Mod Loader: `NeoForge`
* Mod ID: `Undecided`
* Java version:

  * Must be automatically matched to the official recommended version for the target Minecraft version.
  * Do not manually specify a Java version that is incompatible with the target Minecraft version.
  * When upgrading the Minecraft version, also check and update the Java version requirement.
* Build tool: Gradle
* GeckoLib usage: `To be confirmed`
* Data Generation usage: `To be confirmed`

## Mod ID Rules

Before the project starts, if the Mod ID has not been decided:

* Ask the user for the mod name or intended Mod ID first.
* Generate a recommended Mod ID based on NeoForge and Minecraft resource naming conventions.
* The recommended Mod ID must use:

```text
lower_snake_case
```

Example:

```text
Crystal Expansion
↓
crystal_expansion
```

```text
Ancient Magic
↓
ancient_magic
```

```text
DragonTech
↓
dragon_tech
```

After generating the recommendation, show the user:

```text
Original name:
Recommended Mod ID:
Recommended package name:
Recommended resource path:
```

The Mod ID may only be used officially after user confirmation.

Without user approval:

* Do not create the final package name.
* Do not create the final resource path.
* Do not write to `mods.toml`.
* Do not write to `neoforge.mods.toml`.
* Do not generate final release configuration.

## General Principles

* Prioritize consistency between model assets, resource paths, registration code, and the client rendering pipeline.
* Do not modify only Java code while ignoring models, textures, blockstates, item models, lang files, loot tables, recipes, tags, or related resource files.
* Do not add only resource files while forgetting to register the corresponding block, item, entity, renderer, or animation logic.
* All resource paths must use lowercase English letters, numbers, and underscores.
* Resource names must be stable, searchable, and maintainable.
* Do not use spaces, uppercase letters, Chinese file names, or special symbols in resource paths.
* Do not casually change the Mod ID, package name, registry names, or existing resource paths unless explicitly requested.
* Do not perform unrelated refactors, dependency upgrades, repository-wide formatting, or large rewrites.

## Initial Project Planning

When the task involves new mod design, gameplay system design, model asset planning, creature/block/item system design, project architecture design, or breaking down a feature from scratch:

* Do not restrict the length of the plan.
* Be as detailed, specific, and complete as possible.
* The plan must cover:

  * Gameplay goals
  * Model asset list
  * Blockbench file list
  * Texture list
  * Registry object list
  * Resource JSON list
  * Client rendering strategy
  * Animation strategy
  * Data generation strategy
  * Testing strategy
  * Build and release strategy
  * Dual-version compatibility strategy for `1.21.1` and 26.1.2
  * API difference handling strategy
  * Shared resource strategy
* Do not rush into implementation unless the plan is sufficiently clear.
* If key information such as Minecraft version, Mod ID, GeckoLib usage, or similar details is missing, first infer it from existing project files. Ask the user only if it cannot be inferred.

## Blockbench Asset Pipeline

Blockbench source files should preferably be stored in:

```text
assets-src/blockbench/
```

Recommended structure:

```text
assets-src/blockbench/
  blocks/
  items/
  entities/
  animations/
  references/
```

Exported Minecraft resources should go into:

```text
src/main/resources/assets/<modid>/
```

Common structure:

```text
src/main/resources/assets/<modid>/
  blockstates/
  models/
    block/
    item/
  textures/
    block/
    item/
    entity/
  lang/
  geo/
  animations/
```

For normal block or item models:

* Blockbench source files: `assets-src/blockbench/blocks/` or `assets-src/blockbench/items/`
* Exported models: `src/main/resources/assets/<modid>/models/block/` or `models/item/`
* Textures: `src/main/resources/assets/<modid>/textures/block/` or `textures/item/`
* Blockstates: `src/main/resources/assets/<modid>/blockstates/`
* Item models: `src/main/resources/assets/<modid>/models/item/`

For GeckoLib animated entities:

* Blockbench source files: `assets-src/blockbench/entities/`
* Geometry models: `src/main/resources/assets/<modid>/geo/*.geo.json`
* Animation files: `src/main/resources/assets/<modid>/animations/*.animation.json`
* Textures: `src/main/resources/assets/<modid>/textures/entity/*.png`

Do not heavily edit Blockbench-exported JSON files by hand unless explicitly requested or fixing an export error.

If model structure, bones, pivots, UVs, or animations need to be changed:

1. Prefer modifying the `.bbmodel` source file.
2. Re-export the corresponding JSON files.
3. Confirm that the exported resource paths still match code references.
4. In the final response, explain which files are source files and which files are exported results.

## Resource Naming Rules

All registry names, model names, texture names, and animation names must use:

```text
lower_snake_case
```

Examples:

```text
crystal_golem
crystal_golem_spawn_egg
ancient_workbench
runestone_core
```

Forbidden:

```text
CrystalGolem
crystal-golem
crystal golem
水晶傀儡
```

Resource paths must remain consistent.

Entity example:

```text
geo/crystal_golem.geo.json
animations/crystal_golem.animation.json
textures/entity/crystal_golem.png
```

Block example:

```text
blockstates/ancient_workbench.json
models/block/ancient_workbench.json
models/item/ancient_workbench.json
textures/block/ancient_workbench.png
```

Item example:

```text
models/item/runestone_core.json
textures/item/runestone_core.png
```

## Mod Code Principles

When adding new content, always check the full integration chain.

When adding an item, check:

* Item registration
* Creative mode tab or item group
* Item model JSON
* Item texture
* Localization lang entry
* Recipe, if applicable
* Tags, if applicable

When adding a block, check:

* Block registration
* BlockItem registration
* Blockstate JSON
* Block model JSON
* Item model JSON
* Block texture
* Loot table
* Required tool tags, if applicable
* Localization lang entry
* Recipe, if applicable

When adding an entity, check:

* EntityType registration
* Spawn egg, if applicable
* Attribute registration
* AI / goals / behavior
* Renderer
* Model / GeoModel
* Texture
* Animation controller, if applicable
* Client registration logic
* Entity localization
* Spawn rules, if applicable
* Loot table, if applicable

When adding an animated entity, check:

* `.geo.json`
* `.animation.json`
* Texture path
* Animation names
* Animation names used in Java animation controllers
* State transitions such as idle / walk / attack / death / special
* Client rendering registration
* Dedicated server must not load client-only classes

## Client and Server Separation

Client code and common code must be strictly separated.

Client-only content includes:

* Renderer
* Model
* Layer
* Screen
* Keybind
* Particle rendering
* GeckoLib renderer
* Client initialization logic

Do not directly reference client classes from the server initialization path.

This project uses NeoForge only:

* Client rendering registration must be placed in NeoForge Client Setup or a safe client-side event bus path.
* Dedicated Server must not load client rendering classes.
* All client logic must be isolated through `Dist` or a client-only entry point.

## GeckoLib Rules

If this project uses GeckoLib:

* Do not treat GeckoLib models as normal vanilla models.
* Keep `.geo.json`, `.animation.json`, texture paths, and Java `GeoModel` `ResourceLocation` references consistent.
* Animation names must exactly match the names in `.animation.json`.
* Before adding a new animation, inspect existing controller naming and state machine logic.
* Do not directly access client renderers or models from server logic.
* After modifying animation logic, at minimum run a client startup verification.
* If an entity does not need animation, do not introduce GeckoLib unnecessarily.

## Data Generation

If the project already has Data Generation:

* Prefer using datagen to generate repetitive JSON files such as recipes, loot tables, blockstates, models, tags, and lang entries.
* Do not handwrite large amounts of JSON that can be generated reliably by datagen unless the project currently has no datagen pipeline.
* After modifying datagen, run the corresponding generation command.
* After running datagen, inspect the generated diff to avoid overwriting unrelated resources.

If the project does not have Data Generation:

* Manual JSON maintenance is acceptable.
* When maintaining JSON manually, make sure paths, registry names, model references, and texture references are consistent.
* Do not introduce datagen without a clear reason unless explicitly requested or repetitive resources have clearly become unmanageable.

## Common Issue Prevention

When encountering the following issues, do not only fix the current error. Also check related resources of the same type.

### Purple-and-black missing texture

Check:

* Whether the texture path is correct
* Whether the PNG file exists
* Whether the texture key in JSON matches
* Whether the Blockbench export still points to an old name
* Whether the file name has incorrect capitalization

### Block displays as a missing model

Check:

* Whether the blockstate exists
* Whether the model path in the blockstate is correct
* Whether the block model exists
* Whether the item model exists
* Whether the registry name matches the resource file name

### Item has no model

Check:

* Whether `models/item/<id>.json` exists
* Whether the parent is correct
* Whether the texture layer is correct
* Whether the item registry name matches the model file name

### Entity is invisible

Check:

* Whether the EntityType is registered
* Whether the renderer is registered on the client
* Whether the model path is correct
* Whether the texture path is correct
* Whether the entity dimensions are reasonable
* Whether the spawn egg or spawn logic is correct

### Animation does not play

Check:

* Whether `.animation.json` exists
* Whether the animation name exactly matches the Java code
* Whether the controller is registered
* Whether the predicate / trigger condition is being called
* Whether the current entity state satisfies the animation transition condition
* Whether the GeckoLib version matches the current Minecraft and NeoForge versions

### Dedicated Server crash

First check:

* Whether the server is loading client classes
* Whether common initialization code references renderers, models, screens, or keybinds
* Whether client registration is placed in the correct client entry point

## Codex Modification Strategy

Before starting a task:

1. Identify the task type:

   * Pure model asset work
   * Pure code work
   * Model + code integration
   * New block
   * New item
   * New entity
   * New animation
   * Bug fix
2. Find the smallest relevant set of files.
3. Prefer using `rg` to search registry names, resource paths, and animation names.
4. Do not scan `build`, `out`, `run`, `.gradle`, `node_modules`, `generated`, `vendor`, or similar directories unless clearly necessary.

During implementation:

* Keep changes focused.
* Update resources and code together.
* Do not implement only half of the integration chain.
* Do not introduce unrelated new systems.
* Do not casually upgrade Minecraft, NeoForge, mappings, GeckoLib, or Gradle versions.
* Do not modify lock files or build configuration unless explicitly requested.
* When dual-version compatibility is involved, prefer a shared-code strategy.
* Evaluate API differences between `1.21.1` and `26.1.2`.

Before finishing:

* Check that all newly added resources are referenced by code.
* Check that all resources referenced by code actually exist.
* Check resource path capitalization.
* Check that client classes are not directly loaded by the server.
* Check that lang entries are complete.
* Check that build or client startup verification passes.
* Check dual-version compatibility status.

## Recommended Verification Commands

Choose the fastest effective verification based on the actual project.

Common commands:

```bash
./gradlew build
./gradlew test
./gradlew runClient
./gradlew runData
```

On Windows:

```powershell
.\gradlew.bat build
.\gradlew.bat test
.\gradlew.bat runClient
.\gradlew.bat runData
```

Verification priority:

1. Small changes: run the fastest relevant check.
2. New resources: at least check resource paths and build.
3. New entity or animation: prioritize `runClient`.
4. Datagen changes: run `runData` and inspect the generated diff.
5. Common initialization or registration changes: run `build`.
6. Suspected server-side client class loading: run the Dedicated Server task if the project provides one.
7. Before release: verify both target versions, `1.21.1` and `26.1.2`.

If commands cannot be run, explain the exact reason and provide the commands the user should run.

## Long-Term Memory and Issue Persistence

When the same type of issue appears repeatedly, Codex must persist stable rules into project documentation.

Preferred files to update:

```text
AGENTS.md
docs/codex-memory.md
docs/known-issues.md
```

Record format:

```md
### Issue Name

- Trigger scenario:
- Error symptoms:
- Root cause:
- Correct approach:
- Prevention rule:
- Related files or directories:
- Recommended verification command:
```

Only write long-term rules for issues that are stable, reusable, and likely to appear again in the future.

Do not write:

* Secrets
* Tokens
* Account information
* Private information
* One-off debug logs
* Unverified guesses
* Temporary requirements

## Final Response Requirements

For planning tasks, the final response should include:

* Project understanding
* Goals and non-goals
* Model asset list
* Code module list
* Resource file list
* Recommended directory structure
* Dual-version compatibility strategy
* Implementation phases
* Detailed task breakdown
* Acceptance criteria
* Risks and mitigations
* Recommended next steps

For implementation tasks, the final response should include:

* What changed
* Files touched
* Which models / textures / animations / JSON files were added or modified
* Which registration code was added or modified
* Commands run and results
* Tests not run
* Dual-version compatibility status
* Risks, assumptions, or follow-up work, if any

If the task involves Blockbench files, the final response must state:

* Whether the `.bbmodel` source file was modified
* Whether model JSON was re-exported
* Whether textures were modified
* Whether animation files were modified
* Whether model resources and code references are aligned
