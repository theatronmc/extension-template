package com.example.luckperms

import com.example.luckperms.entries.action.AddToGroup
import com.example.luckperms.entries.condition.InGroup
import com.apeyron.theatron.api.flow.FlowExtensionContract
import com.apeyron.theatron.extensions.sdk.ExtensionBlueprint
import com.apeyron.theatron.extensions.sdk.extension
import com.apeyron.theatron.extensions.sdk.runtime.ContractKey
import com.apeyron.theatron.extensions.sdk.runtime.EntryRegistrar
import com.apeyron.theatron.extensions.sdk.runtime.EntryValue
import com.apeyron.theatron.extensions.sdk.runtime.EvaluationContext
import com.apeyron.theatron.extensions.sdk.runtime.LifecycleContext
import com.apeyron.theatron.extensions.sdk.runtime.RuntimeExtension
import net.luckperms.api.LuckPerms
import net.luckperms.api.LuckPermsProvider

// Every entry names the module contract it runs under. These entries call only LuckPerms,
// so they name the Flow contract, like the basic example.
internal val Flow = ContractKey("theatron:flow", FlowExtensionContract.VERSION, FlowExtensionContract::class.java)

internal fun EvaluationContext.string(key: String): String = (values.getValue(key) as EntryValue.StringValue).value

/**
 * Build-time description of the extension. LuckPerms itself is declared in `build.gradle.kts`
 * (`paper { dependency("LuckPerms", ...) }`), not here.
 */
class LuckPermsBlueprint : ExtensionBlueprint {
    override val runtimeClass: String = LuckPermsRuntime::class.java.name

    override fun describe(target: String) = extension("example:luckperms", "1.0.0", target) {
        module(Flow.id, Flow.version)
        InGroup.describe(this)
        AddToGroup.describe(this)
    }
}

/**
 * Loaded by Theatron only when LuckPerms is enabled and inside the declared version range.
 * [initialize] obtains the LuckPerms API once; [shutdown] drops it when LuckPerms or Theatron
 * deactivates the extension.
 */
class LuckPermsRuntime : RuntimeExtension {
    @Volatile
    private var luckPerms: LuckPerms? = null

    private fun luckPerms(): LuckPerms = checkNotNull(luckPerms) { "LuckPerms is not available" }

    override fun register(entries: EntryRegistrar) {
        InGroup.register(entries, ::luckPerms)
        AddToGroup.register(entries, ::luckPerms)
    }

    override fun initialize(context: LifecycleContext) {
        val api = LuckPermsProvider.get()
        luckPerms = api
        context.logger.info("Using LuckPerms ${api.pluginMetadata.version}")
    }

    override fun shutdown(context: LifecycleContext) {
        luckPerms = null
    }
}
