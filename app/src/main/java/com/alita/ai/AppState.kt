package com.alita.ai

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

const val DEFAULT_WA_CUSTOMER = "Assalam o Alaikum, main abhi busy hoon. Aapka message note kar liya hai, jaldi reply kiya jayega."
const val DEFAULT_WA_FRIENDS = "Hi! Main thodi der mein reply karta hoon."
const val DEFAULT_WA_FAMILY = "Ji, main abhi available nahi hoon. Thodi der mein baat karta hoon."
const val DEFAULT_WA_UNKNOWN = "Assalam o Alaikum, aap kaun bol rahe hain? Message ka reason batayen."

class AppState(ctx: Context) {
    private val p = ctx.getSharedPreferences("alita_prefs", Context.MODE_PRIVATE)

    var name by mutableStateOf(p.getString("name", "ALiTA") ?: "ALiTA")
    var ownerName by mutableStateOf(p.getString("owner_name", "Sanwal") ?: "Sanwal")
    var language by mutableStateOf(p.getString("language", "English") ?: "English")
    var theme by mutableStateOf(p.getInt("theme", 0))
    var voiceEngine by mutableStateOf(p.getString("voice_engine", "Gemini Fast") ?: "Gemini Fast")
    var liveModel by mutableStateOf(p.getString("live_model", "gemini-3.8-live") ?: "")

    var waEnabled by mutableStateOf(p.getBoolean("wa_enabled", false))
    var waCustomer by mutableStateOf(p.getString("wa_customer", DEFAULT_WA_CUSTOMER) ?: DEFAULT_WA_CUSTOMER)
    var waFriends by mutableStateOf(p.getString("wa_friends", DEFAULT_WA_FRIENDS) ?: DEFAULT_WA_FRIENDS)
    var waFamily by mutableStateOf(p.getString("wa_family", DEFAULT_WA_FAMILY) ?: DEFAULT_WA_FAMILY)
    var waUnknown by mutableStateOf(p.getString("wa_unknown", DEFAULT_WA_UNKNOWN) ?: DEFAULT_WA_UNKNOWN)

    fun saveAll() {
        name = name.ifBlank { "ALiTA" }
        ownerName = ownerName.ifBlank { "Sanwal" }
        p.edit()
            .putString("name", name)
            .putString("owner_name", ownerName)
            .putString("language", language)
            .putInt("theme", theme)
            .putString("voice_engine", voiceEngine)
            .putString("live_model", liveModel.trim())
            .putBoolean("wa_enabled", waEnabled)
            .putString("wa_customer", waCustomer)
            .putString("wa_friends", waFriends)
            .putString("wa_family", waFamily)
            .putString("wa_unknown", waUnknown)
            .apply()
    }
}
