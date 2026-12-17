package com.nyxulrix.budgeter.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import com.nyxulrix.budgeter.ai.Ai
import com.nyxulrix.budgeter.ai.PRESETS
import com.nyxulrix.budgeter.ai.Provider
import com.nyxulrix.budgeter.ai.preset

/** The active AI login if it has a key, else null (then show [AiKeyDialog]). */
fun readyAi(ctx: android.content.Context): Provider? = Ai.active(ctx)?.takeIf { Ai.hasKey(ctx, it) }

/**
 * Asks for an AI key right where an action needs one; [onDone] gets the saved login (carry on) or null (cancelled).
 * Saved like a key added in Profile → AI: encrypted with the Android Keystore, sent only to the provider.
 */
@Composable
fun AiKeyDialog(onDone: (Provider?) -> Unit) {
    val ctx = LocalContext.current
    val active = remember { Ai.active(ctx) }
    val choices = remember { PRESETS.filter { it.id != "custom" }.map { it.id } } // a custom server needs a URL: Profile → AI
    var presetId by remember { mutableStateOf(active?.preset?.takeIf { it != "custom" } ?: "gemini") }
    var key by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(150); runCatching { focus.requestFocus() } } // once the dialog window is up
    val pr = preset(presetId)
    fun save() {
        if (key.isBlank()) return
        // An active login of this kind that lost its key gets the key back; otherwise a new login.
        val p = active?.takeIf { it.preset == presetId } ?: Provider(preset = presetId, label = pr.name, base = pr.base, model = pr.model)
        Ai.save(ctx, p, key)
        Ai.setActive(ctx, p.id)
        onDone(p)
    }
    PixelDialog("AI key needed", { onDone(null) }) {
        Small("This uses AI with your own key. Paste one to carry on. It stays encrypted on this phone and only goes to the provider you pick.")
        Choice(choices, presetId, { preset(it).name }, { presetId = it })
        Small(pr.note)
        PixelField(key, { key = it }, "${pr.name} API key", keyboard = KeyboardType.Password, onSubmit = ::save, focus = focus)
        PixelButton("Get a key", { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pr.keyUrl))) }, Modifier.fillMaxWidth(), kind = Kind.SECONDARY)
        PixelButton("Save and continue", ::save, Modifier.fillMaxWidth(), enabled = key.isNotBlank())
        Small("Change or remove it later in Profile → AI.")
    }
}
