package cl.lunablanca.app

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var preferences: LunaPreferences
    private lateinit var statusCard: LinearLayout
    private lateinit var statusTitle: TextView
    private lateinit var statusDetail: TextView
    private lateinit var roleButton: Button
    private lateinit var protectionSwitch: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences = LunaPreferences(this)
        setContentView(buildContent())
    }

    override fun onResume() {
        super.onResume()
        refreshRoleStatus()
    }

    @Suppress("DEPRECATION")
    private fun buildContent(): View {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(246, 247, 251))
            isFillViewport = true
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(42), dp(24), dp(36))
        }

        content.addView(TextView(this).apply {
            text = "☾"
            textSize = 48f
            setTextColor(Color.rgb(47, 61, 126))
            gravity = Gravity.CENTER_HORIZONTAL
        })
        content.addView(TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_HORIZONTAL
            setTextColor(Color.rgb(28, 34, 64))
        })
        content.addView(TextView(this).apply {
            text = getString(R.string.tagline)
            textSize = 16f
            gravity = Gravity.CENTER_HORIZONTAL
            setTextColor(Color.rgb(92, 97, 122))
            setPadding(0, dp(6), 0, dp(28))
        })

        statusTitle = label("Revisando protección…", 18f, true)
        statusDetail = label("", 14f, false).apply { setPadding(0, dp(8), 0, 0) }
        roleButton = primaryButton("Activar en Android").apply {
            setOnClickListener { requestScreeningRole() }
        }
        statusCard = card().apply {
            addView(statusTitle)
            addView(statusDetail)
            addView(roleButton, matchWrap(top = 18))
        }
        content.addView(statusCard, matchWrap(bottom = 18))

        val protectionCard = card()
        protectionSwitch = Switch(this).apply {
            text = "Protección activa"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            isChecked = preferences.enabled
            setTextColor(Color.rgb(28, 34, 64))
            setOnCheckedChangeListener { _, checked ->
                preferences.enabled = checked
                refreshRoleStatus()
            }
        }
        protectionCard.addView(protectionSwitch)
        protectionCard.addView(label(
            "Android entrega a Luna Blanca las llamadas de números que no están en tu agenda. Tus contactos siguen sonando normalmente.",
            14f,
            false
        ).apply { setPadding(0, dp(10), 0, dp(12)) })

        protectionCard.addView(label("Qué hacer con las llamadas desconocidas", 15f, true))
        val modes = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val block = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Bloquear completamente"
            textSize = 15f
        }
        val silence = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Dejar entrar, pero en silencio"
            textSize = 15f
        }
        modes.addView(block)
        modes.addView(silence)
        modes.check(if (preferences.mode == ScreeningMode.BLOCK) block.id else silence.id)
        modes.setOnCheckedChangeListener { _, checkedId ->
            preferences.mode = if (checkedId == block.id) ScreeningMode.BLOCK else ScreeningMode.SILENCE
        }
        protectionCard.addView(modes)
        content.addView(protectionCard, matchWrap(bottom = 18))

        val privacyCard = card()
        privacyCard.addView(label("Privacidad primero", 18f, true))
        privacyCard.addView(label(
            "Luna Blanca funciona en tu teléfono. No usa Internet, no crea cuentas y no envía tus contactos ni tus llamadas a ningún servidor.",
            14f,
            false
        ).apply { setPadding(0, dp(8), 0, 0) })
        content.addView(privacyCard, matchWrap(bottom = 18))

        content.addView(Button(this).apply {
            text = "Abrir ajustes de llamadas"
            isAllCaps = false
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
            }
        })

        scroll.addView(content)
        return scroll
    }

    private fun refreshRoleStatus() {
        val roleManager = getSystemService(RoleManager::class.java)
        val available = roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true
        val active = available && roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)

        when {
            !available -> {
                statusTitle.text = "No compatible"
                statusDetail.text = "Este teléfono no ofrece el rol de filtrado de llamadas requerido."
                statusCard.setBackgroundColor(Color.rgb(255, 238, 238))
                roleButton.visibility = View.GONE
            }
            active && preferences.enabled -> {
                statusTitle.text = "Tu tranquilidad está protegida"
                statusDetail.text = "Los números ajenos a tu agenda serán ${if (preferences.mode == ScreeningMode.BLOCK) "bloqueados" else "silenciados"}."
                statusCard.setBackgroundColor(Color.rgb(228, 245, 235))
                roleButton.visibility = View.GONE
            }
            active -> {
                statusTitle.text = "Protección en pausa"
                statusDetail.text = "Activa el interruptor para volver a filtrar llamadas desconocidas."
                statusCard.setBackgroundColor(Color.rgb(255, 246, 221))
                roleButton.visibility = View.GONE
            }
            else -> {
                statusTitle.text = "Falta un último paso"
                statusDetail.text = "Android necesita tu autorización para que Luna Blanca filtre llamadas."
                statusCard.setBackgroundColor(Color.rgb(238, 240, 252))
                roleButton.visibility = View.VISIBLE
            }
        }
    }

    private fun requestScreeningRole() {
        val roleManager = getSystemService(RoleManager::class.java) ?: return
        if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            startActivityForResult(
                roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),
                REQUEST_SCREENING_ROLE
            )
        }
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(20), dp(20), dp(20))
        background = getDrawable(R.drawable.card_background)
        elevation = dp(2).toFloat()
    }

    private fun label(value: String, size: Float, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(Color.rgb(38, 43, 70))
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setLineSpacing(0f, 1.12f)
    }

    private fun primaryButton(value: String) = Button(this).apply {
        text = value
        isAllCaps = false
        textSize = 15f
        setTextColor(Color.WHITE)
        backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(60, 75, 157))
    }

    private fun matchWrap(top: Int = 0, bottom: Int = 0) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply {
        topMargin = dp(top)
        bottomMargin = dp(bottom)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val REQUEST_SCREENING_ROLE = 100
    }
}
