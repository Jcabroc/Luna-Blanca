package cl.lunablanca.app

import android.telecom.Call
import android.telecom.CallScreeningService

class LunaCallScreeningService : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val preferences = LunaPreferences(this)
        val decision = ScreeningPolicy.decide(preferences.enabled, preferences.mode)

        val response = CallResponse.Builder()
            .setDisallowCall(decision.disallow)
            .setRejectCall(decision.reject)
            .setSilenceCall(decision.silence)
            .setSkipNotification(decision.skipNotification)
            .setSkipCallLog(false)
            .build()

        respondToCall(callDetails, response)
    }
}
