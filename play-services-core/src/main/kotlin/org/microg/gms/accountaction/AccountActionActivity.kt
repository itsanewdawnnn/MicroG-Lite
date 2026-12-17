package org.microg.gms.accountaction

import android.accounts.Account
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.R
import org.microg.gms.accountaction.Requirement.ALLOW_MICROG_GCM
import org.microg.gms.accountaction.Requirement.ENABLE_CHECKIN
import org.microg.gms.accountaction.Requirement.ENABLE_GCM
import org.microg.gms.accountaction.Requirement.ENABLE_LOCKSCREEN
import org.microg.gms.common.Constants
import org.microg.gms.ui.AskPushPermission
import org.microg.gms.ui.MainSettingsActivity

class AccountActionActivity : AppCompatActivity() {

    private var accountName: String = "<?>"
    private var requirements: List<Requirement> = emptyList()
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val action = intent.getSerializableExtra(INTENT_KEY_USER_ACTION) as? UserSatisfyRequirements
        requirements = action?.actions?.toList() ?: emptyList()
        accountName = intent.getStringExtra(INTENT_KEY_ACCOUNT_NAME) ?: "<?>"

        val scrollView = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        scrollView.addView(content)
        setContentView(scrollView)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        content.removeAllViews()

        content.addView(TextView(this).apply {
            text = getString(R.string.auth_action_activity_header)
            textSize = 22f
        })

        content.addView(TextView(this).apply {
            text = getString(R.string.auth_action_activity_explanation, accountName)
            setPadding(0, dp(12), 0, dp(16))
        })

        for (requirement in requirements) {
            val completed = checkRequirementSatisfied(requirement)
            content.addView(Button(this).apply {
                text = getString(requirementTitle(requirement))
                isEnabled = !completed
                isAllCaps = false
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                setOnClickListener { openRequirement(requirement) }
            })
            content.addView(TextView(this).apply {
                text = getString(requirementDescription(requirement))
                setPadding(dp(8), 0, dp(8), dp(12))
            })
        }

        val allSatisfied = requirements.all { checkRequirementSatisfied(it) }
        content.addView(Button(this).apply {
            text = getString(R.string.auth_action_activity_finish)
            isEnabled = allSatisfied
            setOnClickListener { finish() }
        })
    }

    private fun openRequirement(requirement: Requirement) {
        when (requirement) {
            ENABLE_CHECKIN, ENABLE_GCM -> startActivity(Intent(this, MainSettingsActivity::class.java))
            ALLOW_MICROG_GCM -> startActivity(Intent(this, AskPushPermission::class.java).apply {
                putExtra(AskPushPermission.EXTRA_REQUESTED_PACKAGE, Constants.GMS_PACKAGE_NAME)
                putExtra(AskPushPermission.EXTRA_FORCE_ASK, true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
            })
            ENABLE_LOCKSCREEN -> {
                val intent = try {
                    Intent(Settings.ACTION_SECURITY_SETTINGS)
                } catch (e: Exception) {
                    Intent(Settings.ACTION_SETTINGS)
                }
                startActivity(intent)
            }
        }
    }

    private fun requirementTitle(requirement: Requirement): Int = when (requirement) {
        ENABLE_CHECKIN -> R.string.auth_action_step_enable_checkin
        ENABLE_GCM -> R.string.auth_action_step_enable_gcm
        ALLOW_MICROG_GCM -> R.string.auth_action_step_allow_microg_gcm
        ENABLE_LOCKSCREEN -> R.string.auth_action_step_enable_lockscreen
    }

    private fun requirementDescription(requirement: Requirement): Int = when (requirement) {
        ENABLE_CHECKIN -> R.string.auth_action_step_enable_checkin_description
        ENABLE_GCM -> R.string.auth_action_step_enable_gcm_description
        ALLOW_MICROG_GCM -> R.string.auth_action_step_allow_microg_gcm_description
        ENABLE_LOCKSCREEN -> R.string.auth_action_step_enable_lockscreen_description
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val INTENT_KEY_USER_ACTION = "userAction"
        private const val INTENT_KEY_ACCOUNT_NAME = "accountName"

        fun createIntent(context: Context, account: Account, action: UserSatisfyRequirements): Intent =
            Intent(context, AccountActionActivity::class.java).apply {
                putExtra(INTENT_KEY_USER_ACTION, action)
                putExtra(INTENT_KEY_ACCOUNT_NAME, account.name)
            }
    }
}
