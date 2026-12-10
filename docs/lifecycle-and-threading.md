# Lifecycle and threading

## Extensions are not sandboxed

Extension code runs inside the Paper server process with the same privileges as any plugin: it can
call the Paper API, the APIs of the plugins it declares, the file system and the network. Theatron
checks a jar's structure, ABI, targets and declared providers before loading it; it does not limit
what the code does. Installing an extension is an operator decision, made the same way as
installing a plugin: install only jars you built or whose source you trust.

An extension has two classes:

- the **blueprint** (`ExtensionBlueprint`), which runs only at build time. Its `describe` returns
  the descriptor that becomes `extension.json`: the extension id and version, the module contracts
  it uses and its entries (events, conditions, values, actions, behaviors) with their fields and
  ports. It names the runtime class.
- the **runtime** (`RuntimeExtension`), which Theatron loads on the server.

## On the server

1. **Load.** Theatron reads the jar, checks the runtime descriptor and ABI, validates the
   manifest, checks that the server's target is among the manifest's targets and resolves the
   declared provider plugins. A jar that fails is refused with a console line.
2. **`register(entries)`.** Registers one executor per entry the blueprint declared, with the
   same ids and families, and nothing more. Registration declares executors only; it must not
   start tasks, add listeners or call other plugins.
3. **`initialize(context)`.** Optional. Called once the extension is activated, after every
   plugin on the server has enabled and every declared provider plugin resolved. This is where an
   extension acquires what belongs to it as a whole: another plugin's API, listeners, scheduled
   tasks. The LuckPerms example obtains the LuckPerms API here.
4. Graphs run and call the executors.
5. **`shutdown(context)`.** Optional. Theatron calls it when it deactivates an extension after
   plugin disable, removal or replacement on reload, provider disable, or a failed `initialize`.
   Release everything `initialize` acquired, and tolerate partial initialization. Unlink retires
   graph programs while resident extensions keep their lifecycle state.

`context.logger` logs under Theatron's logger, prefixed with the extension id.

## Hook budget

`initialize` and `shutdown` run on the server thread with a 5 second budget each. Theatron cannot
interrupt a hook: an overrun is detected after the hook returns, and until then the server thread
is blocked. Keep hooks short; do I/O through the other plugin's asynchronous API or in a task you
start and later cancel. An `initialize` that throws or overruns blocks the extension as
`activation_failed`.

## Threads

- Graphs run on the server thread. Module contracts (`context.contracts.require(...)`) must be
  called on it; they refuse other threads.
- Conditions and values are declared `pure`: they must not change anything and should return
  quickly. The LuckPerms condition reads LuckPerms' cached data and changes nothing.
- Actions and behaviors are `suspend` functions. Never block the server thread waiting for work:
  use `context.awaitCompletion(future)` for a `CompletionStage` (the LuckPerms action waits for
  `modifyUser` this way) and `context.pauseTicks(n)` for delays. Both resume on the server thread.
  If the graph is retired while an action waits, only the wait is cancelled: an operation the other
  plugin or module already accepted may still complete.
- An event executor subscribes and returns an `AutoCloseable`; Theatron closes it when the graph
  stops.

## Reload

Local extensions (jars in `plugins/Theatron/extensions/local/`) are reloaded by
`/theatron extensions reload`. The loader scans the folder, keeps active extensions whose JARs
and dependencies are unchanged, and deactivates the affected extensions in reverse dependency order.
It loads replacements and retries blocked extensions. Each replaced class loader has its own static state.
First-party extensions change at a server restart.

## Blocked states

`/theatron extensions` lists each extension as `active` or `blocked` with a reason:

| Reason | Meaning |
|---|---|
| `provider_missing` | A declared provider plugin is not installed or is disabled. |
| `provider_incompatible` | The provider's version is outside the declared range, or has no readable version. |
| `activation_failed` | `initialize` threw or overran its budget. |

A blocked extension, and every extension that depends on it, does not load; the others run. Graphs
that use a blocked extension are skipped and reported. A blocked local extension is retried by
`/theatron extensions reload`. If a provider plugin is disabled while the server runs, the
extension's graphs stop, its `shutdown` runs and it is reported as `provider_missing`.

Jars that fail the load checks are listed as `refused` with a reason (for example a duplicate id
or an id that belongs to a first-party extension).
