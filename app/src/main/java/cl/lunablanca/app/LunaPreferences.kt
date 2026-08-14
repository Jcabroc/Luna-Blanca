package cl.lunablanca.app

import android.content.Context

class LunaPreferences(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = preferences.getBoolean(KEY_ENABLED, true)
        set(value) = preferences.edit().putBoolean(KEY_ENABLED, value).apply()

    var mode: ScreeningMode
        get() = runCatching {
            ScreeningMode.valueOf(
                preferences.getString(KEY_MODE, ScreeningMode.BLOCK.name)
                    ?: ScreeningMode.BLOCK.name
            )
        }.getOrDefault(ScreeningMode.BLOCK)
        set(value) = preferences.edit().putString(KEY_MODE, value.name).apply()

    companion object {
        private const val FILE_NAME = "luna_blanca_preferences"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_MODE = "mode"
    }
}
