# Help someone build a local Theatron extension

Work from this starter's root. The Gradle wrapper resolves the public Kotlin SDK.
Answer in the user's language. Ask about observable gameplay (what happens, when,
and to whom). Make routine Kotlin and Gradle choices yourself.

## Choose the smallest working example

- For events and actions, start in `basic/`. Read `BasicExtension.kt` and the
  entry files it registers. If an existing node already exposes the requested
  setting, show the user how to configure and connect it in Flow. For instance,
  the greeting accepts custom text and substitutes `{player}` at runtime.
- For another Paper plugin's API, start in `luckperms/`. Follow
  [providers and licensing](docs/providers-and-licensing.md) for compile-only
  dependencies, provider version ranges and missing-provider diagnostics.
- For a new extension, follow the [rename checklist](README.md#rename-the-example).
  Pick a publisher namespace of the user's own and keep extension, entry and
  context IDs consistent. Preserve IDs already used by published graphs.

## Implement the gameplay

Use the APIs in the pinned SDK. Follow the examples' split between a build-time
blueprint that describes entries and a runtime that registers one executor per
entry with the same ID and family. Gradle generates the descriptors. Give ports
and editable fields labels a server creator will understand in the Flow editor.

For listeners, scheduled work, async actions, provider access or reload, read
[lifecycle and threading](docs/lifecycle-and-threading.md) before implementing.
Keep pure game rules independently testable and add tests beside the module's
existing tests. Document what the extension reads or changes on the server.

## Build for the user's server

Read the actual Paper version from the local server if available, or ask for
the output of its `/version` command. Match it against `theatronTargets` in
`gradle.properties`. If it is absent, explain the mismatch before packaging.
For host ABI, Java toolchain or module requirements, use
[compatibility](docs/compatibility.md).

Run the wrapper from the starter root with JDK 21. For example, for the basic
module on Paper 1.21.4, run `./gradlew :basic:build -Ptheatron.target=paper-1.21.4`
(PowerShell: `.\gradlew.bat :basic:build -Ptheatron.target=paper-1.21.4`).
Substitute the actual module and target. This builds the thin JAR and runs
tests and compatibility checks. After success, locate the matching JAR in
that module's `build/libs/` and give its exact path.

## Walk through the first in-game test

1. Identify the local server and required modules or providers. Both starter
   examples require Theatron's Flow module. Install the selected JAR in
   `plugins/Theatron/extensions/local/` under that server.
2. Run `/theatron extensions reload`, then `/theatron extensions <id>` with
   the actual blueprint ID. If it fails, use the reported reason and server log.
3. For Flow entries, explain the specific graph wiring and publish it to the
   server. For the greeting, connect **When a player joins** to **Greet** and
   **Player name** to **Player name**. Set **Greeting**, then rejoin the server
   and check that the chat message contains the joining player's name.
4. Report which checks ran. If only the build ran, give the user the remaining
   server steps and expected result so they can verify gameplay themselves.
