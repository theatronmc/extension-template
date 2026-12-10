# Providers and licensing

A **provider** is another Paper plugin whose API an extension calls directly. The `luckperms/`
module is an example of one; nothing in Theatron depends on LuckPerms.

## Declaring a provider

Two lines in the module's `build.gradle.kts`:

```kotlin
dependencies {
    compileOnly("net.luckperms:api:5.4")
}

theatron {
    extension {
        paper {
            dependency("LuckPerms", "5.4..<6")
        }
    }
}
```

- `compileOnly` makes the API available to the compiler without packaging it. The provider plugin
  supplies its own classes on the server.
- `dependency(plugin, range)` names the plugin as Paper knows it (its `name` in `plugin.yml` or
  `paper-plugin.yml`; compared ignoring case) and the versions the extension accepts:

| Range | Accepts |
|---|---|
| (omitted) | any version |
| `5.4..` | 5.4 or newer |
| `5.4..<6` | 5.4 up to, not including, 6 |
| `5.4..<=5.9` | 5.4 up to and including 5.9 |

Versions are dotted numbers with one to four components; a missing component counts as zero.
Theatron compares the leading dotted number of the version the plugin reports. Declarations land
in `extension.json` as `providers` (at most 16, one per plugin).

Your extension's classes can see the host API and the classes of the plugins it declares and that
resolved. Other plugins' classes are invisible to it, so declare every plugin you call.

## Missing or incompatible providers

Theatron resolves providers when it activates the extension, after every plugin has enabled:

- plugin missing or disabled: the extension is blocked as `provider_missing`;
- version outside the range, or not readable: blocked as `provider_incompatible`.

Only the extensions that declare the plugin are blocked; the rest of the server and the other
extensions run. Graphs that use a blocked extension are skipped and reported in Flow Check. Install
or update the plugin, then run `/theatron extensions reload` (for local extensions) to retry.

Inside a running extension, the example entries treat an unusable input differently by family:
**Player is in group** returns false when there is no player, the group name is invalid or
LuckPerms has not loaded the player, while **Add player to group** fails the action (and stops that
path) when there is no player, the name is invalid or the group does not exist.

Write `initialize` so that it fails loudly when the API is unusable (as `LuckPermsProvider.get()`
does), rather than leaving entries that silently do nothing.

## What the examples do to a server

| Entry | Effect on the server |
|---|---|
| Player joins (example) | Listens for player joins. Changes nothing. |
| Greet the player | Sends the player a chat message. |
| Player is in group | Reads LuckPerms group membership. Changes nothing. |
| Add player to group | Adds the player to a LuckPerms group, saved by LuckPerms. A group can carry any permission, including administrative ones, so a graph using this node can grant those permissions to players. |

Both extensions also run code when they load: the LuckPerms one obtains the LuckPerms API in
`initialize` and logs its version. Keep a table like this in your own extension's README so
operators know what they install.

## Never bundle third-party jars

Keep every provider API `compileOnly`. Bundling (shading) another plugin's API into your jar would
load a second copy of its classes, break at runtime when versions differ, and may break the API's
licence terms. The Theatron jar rules also refuse duplicated SDK, Kotlin and Gson classes.

## Licensing

- This template is MIT licensed (see `LICENSE`). Your extension can use any licence you choose.
- The LuckPerms API (`net.luckperms:api`) is published under the MIT licence. Compiling against it
  does not put its code in your jar.
- Before depending on another plugin's API, check its licence. Some plugin APIs have terms that
  restrict how they may be used or redistributed; `compileOnly` avoids redistributing them, but the
  terms of use still apply to your extension.

## Replacing the LuckPerms example

To integrate a different plugin, for example a hypothetical `MyEconomy`:

1. In `luckperms/build.gradle.kts`, replace `compileOnly("net.luckperms:api:5.4")` with the
   other plugin's API artifact, and add its Maven repository to `dependencyResolutionManagement`
   in `settings.gradle.kts` if it is not on Maven Central.
2. Replace `dependency("LuckPerms", "5.4..<6")` with `dependency("MyEconomy", "<range>")`.
3. In `LuckPermsRuntime.initialize`, obtain the other plugin's API instead of `LuckPermsProvider.get()`
   (often through Bukkit's `ServicesManager`), and release what you acquired in `shutdown`.
4. Rewrite the entries under `entries/` to call that API, and adapt `GroupName` and its test.
5. Rename the module folder, the `include("luckperms")` line, the package, the extension id and
   the `artifactName`, and the module name in the CI workflow (see "Renaming" in the README).

## Removing the LuckPerms example

1. Delete the `luckperms/` folder.
2. Remove `include("luckperms")` from `settings.gradle.kts`.
3. Remove the LuckPerms module from any build or release jobs you add.
