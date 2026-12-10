package com.example.basic

import com.example.basic.entries.action.GreetPlayer
import com.example.basic.entries.event.PlayerJoins
import com.apeyron.theatron.api.flow.FlowExtensionContract
import com.apeyron.theatron.extensions.sdk.ExtensionBlueprint
import com.apeyron.theatron.extensions.sdk.extension
import com.apeyron.theatron.extensions.sdk.runtime.ContractKey
import com.apeyron.theatron.extensions.sdk.runtime.EntryRegistrar
import com.apeyron.theatron.extensions.sdk.runtime.EntryValue
import com.apeyron.theatron.extensions.sdk.runtime.EvaluationContext
import com.apeyron.theatron.extensions.sdk.runtime.RuntimeExtension

internal val Flow = ContractKey("theatron:flow", FlowExtensionContract.VERSION, FlowExtensionContract::class.java)

internal fun EvaluationContext.string(key: String): String = (values.getValue(key) as EntryValue.StringValue).value

/**
 * Build-time description of the extension. The build runs [describe] once per Paper target and
 * writes the result to `extension.json`; it never runs on the server.
 */
class BasicBlueprint : ExtensionBlueprint {
    override val runtimeClass: String = BasicRuntime::class.java.name

    override fun describe(target: String) = extension("example:basic", "1.0.0", target) {
        module(Flow.id, Flow.version)
        PlayerJoins.describe(this)
        GreetPlayer.describe(this)
    }
}

/**
 * Loaded by Theatron on the server. [register] must register an executor for every entry the
 * blueprint declares, and nothing else; it must not acquire resources.
 */
class BasicRuntime : RuntimeExtension {
    override fun register(entries: EntryRegistrar) {
        PlayerJoins.register(entries)
        GreetPlayer.register(entries)
    }
}
