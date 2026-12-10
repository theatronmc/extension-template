# Theatron extension template

Two independent Kotlin examples. `basic` registers a join event with a typed player output and
a greeting action with an editable text input. `luckperms` registers a condition and an
action that call the LuckPerms API.

## Create your first extension with an AI assistant

Download and extract this template, or clone it. Open the folder containing `gradlew`
in your coding assistant. Describe what you want in your own language. For example:

> When a player joins my server, I want them to see “Welcome back, {player}!”.
> Help me build it and walk me through trying it in game.

If you know your Paper version, include it. If you don't, the assistant can help you
find it. The project includes [instructions for coding assistants](AGENTS.md).

## Build your extensions

Use JDK 21 to run Gradle. The wrapper downloads Theatron SDK 0.4.4 and its Gradle plugin
from the public Maven repository. Choose the exact Paper target your server runs.

```sh
./gradlew build -Ptheatron.target=paper-1.21.4
```

Each module writes a thin JAR, a release envelope and a catalog entry under `build/libs/`.
The target appears in each file name. The envelope records the target, manifest and artifact
digests, publisher namespace and source revision.

## Install on a server

Copy a JAR for the server's target to `plugins/Theatron/extensions/local/`, then run
`/theatron extensions reload`. Use `/theatron extensions <id>` to inspect its state.
The LuckPerms example requires LuckPerms in range `5.4..<6`.

Local jars are unsigned and unsandboxed. They run with the rights of any Paper plugin.
Install only builds from sources you trust.

## Rename the example

| Piece | Where to change it |
| --- | --- |
| Publisher namespace | `namespace` in the root build file and the prefix of every extension and entry ID |
| Kotlin package | Source files and package directories, plus the `blueprint` class name in each module |
| Artifact names | `artifactName` in each module's build file |
| Modules | Module directories and `include(...)` in `settings.gradle.kts` |

The server reserves the `theatron:` namespace for first-party extensions. Pick your own namespace.

## Build and verify all targets

```sh
./gradlew -q printTheatronTargets | while IFS= read -r target; do
  ./gradlew build "-Ptheatron.target=$target" || exit
done
./gradlew checkTheatronCompatibility -PtheatronAbi=6
```

The last command must fail with an ABI mismatch. A release job can build the same targets,
then attach each JAR, its `.release.json` envelope and a SHA-256 checksum. The publishing host
is selected separately.

- [Compatibility](docs/compatibility.md)
- [Lifecycle and threading](docs/lifecycle-and-threading.md)
- [Providers and licensing](docs/providers-and-licensing.md)
