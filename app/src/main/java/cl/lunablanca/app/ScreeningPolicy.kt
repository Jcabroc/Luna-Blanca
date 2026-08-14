package cl.lunablanca.app

enum class ScreeningMode {
    BLOCK,
    SILENCE
}

data class ScreeningDecision(
    val disallow: Boolean,
    val reject: Boolean,
    val silence: Boolean,
    val skipNotification: Boolean
)

object ScreeningPolicy {
    fun decide(enabled: Boolean, mode: ScreeningMode): ScreeningDecision {
        if (!enabled) {
            return ScreeningDecision(
                disallow = false,
                reject = false,
                silence = false,
                skipNotification = false
            )
        }

        return when (mode) {
            ScreeningMode.BLOCK -> ScreeningDecision(
                disallow = true,
                reject = true,
                silence = false,
                skipNotification = true
            )

            ScreeningMode.SILENCE -> ScreeningDecision(
                disallow = false,
                reject = false,
                silence = true,
                skipNotification = false
            )
        }
    }
}
