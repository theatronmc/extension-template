# Compatibility

Every version this template depends on is set once, in `gradle.properties`. This page explains
what each one means; it does not repeat the values.

## Versions in gradle.properties

| Property | Meaning |
|---|---|
| `theatronVersion` | The Theatron release whose SDK and Gradle plugin the extensions build against. This version must exist in the configured Maven repository. |
| `theatronAbi` | The runtime ABI that SDK implements. See below. |
| `kotlinVersion` | The Kotlin compiler. Equal to or newer than `theatronKotlinVersion` of the same core release. |

The Gradle version is set by the wrapper (`gradle/wrapper/gradle-wrapper.properties`) and matches
the core's.

For a new SDK release, update `theatronVersion`, `kotlinVersion` and `theatronTargets`.
If the SDK ABI changes, port the extension code and update `theatronAbi`. Build against the
published SDK, or stage it locally when testing release changes.

## Runtime ABI

Each SDK release implements one runtime ABI. Theatron loads an extension only when the ABI it was
built for is exactly the host's ABI; there is no range and no compatibility across ABIs. The root
`build.gradle.kts` declares `theatronAbi` as each module's `abi`. If you bump `theatronVersion` to an
SDK with another ABI without changing `theatronAbi`, the build stops and says so, instead of quietly
producing a jar for the new ABI from unported code.

## Paper targets

A jar is built for one Paper target. The root `build.gradle.kts` lists the targets from `theatronTargets` that every module
supports (`extension.targets(...)`); a module can add more in its own `theatron { extension { } }`.

`./gradlew build` packages the first listed target. Pick another with
`./gradlew build -Ptheatron.target=<target>`. Each target gets its own jar, `.release.json` and
`.catalog.json` in `build/libs/`, named after the target, so builds for different targets sit side
by side.

The SDK decides which targets exist. When a declared target is not supported, the build fails and
lists the supported ones. Without any `targets(...)` a module declares every target of the SDK and builds the newest one by default. The
Theatron plugin adds the target's Paper API, picks its Java release (21 for Paper 1.21.x, 25 for
26.x) and compiles with that toolchain, which is downloaded when it is not installed.

## Server requirements

An extension runs only when the module contracts it names are available on the server. Both
examples name the Flow contract (`theatron:flow`), provided by Theatron's Flow module. The Flow
module does not need WorldGuard or WorldEdit; region triggers in a flow need Theatron's Regions
module, which does. When the Flow module is not loaded, the examples are refused with
`dependency_unresolved`. The LuckPerms example also needs LuckPerms within its declared range.

## Kotlin

The host ships one Kotlin standard library. The Theatron plugin compiles your code at the Kotlin
language and API version of the host's Kotlin, so a newer compiler cannot emit calls the host's
standard library lacks. A compiler older than the host's fails the build.

## What the jar contains

Only your classes, `extension.json` and `theatron-extension-runtime.json`. The SDK, the standard,
the module contracts, Gson, the Kotlin standard library, the Paper API and any provider plugin API
(such as LuckPerms) are compile-only: the server provides them. Do not shade or bundle them.

## What fails the build

`check` (and therefore `build`) runs `checkTheatronCompatibility`, which fails when:

- the declared ABI differs from the SDK's:
  `The extension declares runtime ABI 6, but Theatron extension SDK <version> implements ABI <abi>. ...`
- a declared target is not supported by the SDK:
  `Target 'paper-1.20' is not supported by Theatron extension SDK <version>; supported targets: ...`
- the selected build target is not one of the module's declared targets.

The build also fails when the blueprint's descriptor does not validate against the extension
standard, when the extension id does not start with the module's `namespace`, and when the applied
Kotlin is older than the host's.

Run `checkTheatronCompatibility -PtheatronAbi=6` to exercise the ABI failure. A test job can check that exact diagnostic.
