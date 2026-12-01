package com.kelvinht.moneylife.presentation.onboarding

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.kelvinht.moneylife.MoneyLifeApplication
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.databinding.ActivityOnboardingBinding
import com.kelvinht.moneylife.presentation.home.MainActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class OnboardingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOnboardingBinding
    private val container get() = (application as MoneyLifeApplication).container
    private var step = OnboardingStep.WELCOME
    private var busy = false

    private val backupPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) restoreBackup(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (container.preferences.onboardingComplete) {
            openHome()
            return
        }

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        step = OnboardingStep.fromName(savedInstanceState?.getString(KEY_STEP))
        binding.inputInitialLimit.setText(savedInstanceState?.getString(KEY_BUDGET).orEmpty())
        binding.buttonStart.setOnClickListener { advance() }
        binding.buttonBack.setOnClickListener { previous() }
        binding.buttonSkip.setOnClickListener { completeOnboarding(null) }
        binding.buttonRestore.setOnClickListener { backupPicker.launch(arrayOf("*/*")) }
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (busy) return
                    if (step == OnboardingStep.WELCOME) finish() else previous()
                }
            },
        )
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::binding.isInitialized) {
            outState.putString(KEY_STEP, step.name)
            outState.putString(KEY_BUDGET, binding.inputInitialLimit.text.toString())
        }
        super.onSaveInstanceState(outState)
    }

    private fun advance() {
        if (busy) return
        val budget = OnboardingBudget(binding.inputInitialLimit.text.toString())
        if (step != OnboardingStep.WELCOME && !budget.isValid) {
            step = OnboardingStep.BUDGET
            render()
            binding.inputInitialLimit.error = getString(R.string.custom_limit_invalid)
            return
        }

        if (step == OnboardingStep.SAVINGS) {
            completeOnboarding(budget.limit)
        } else {
            hideKeyboard()
            step = step.next()
            render()
        }
    }

    private fun previous() {
        if (busy) return
        hideKeyboard()
        step = step.previous()
        render()
    }

    private fun render() {
        binding.textStep.text = getString(R.string.onboarding_step_format, step.ordinal + 1, OnboardingStep.entries.size)
        binding.groupWelcome.isVisible = step == OnboardingStep.WELCOME
        binding.groupBudget.isVisible = step == OnboardingStep.BUDGET
        binding.groupSavings.isVisible = step == OnboardingStep.SAVINGS
        binding.buttonBack.isVisible = step != OnboardingStep.WELCOME
        binding.buttonSkip.isVisible = step == OnboardingStep.WELCOME
        binding.buttonStart.setText(
            if (step == OnboardingStep.SAVINGS) R.string.onboarding_start else R.string.onboarding_next,
        )
        binding.buttonStart.isEnabled = !busy
        binding.buttonBack.isEnabled = !busy
        binding.buttonSkip.isEnabled = !busy
        binding.buttonRestore.isEnabled = !busy
        binding.inputInitialLimit.isEnabled = !busy
        binding.progressOnboarding.isVisible = busy
    }

    private fun completeOnboarding(limit: Long?) {
        if (busy) return
        busy = true
        render()
        lifecycleScope.launch {
            try {
                if (limit != null) {
                    val backup = container.csvBackupManager
                    if (!backup.hasLocalData() && backup.hasBackupFile()) {
                        step = OnboardingStep.BUDGET
                        render()
                        binding.inputInitialLimit.error = getString(R.string.onboarding_restore_first)
                        return@launch
                    }
                    if (!container.changeCurrentLimit(limit)) {
                        step = OnboardingStep.BUDGET
                        render()
                        binding.inputInitialLimit.error = getString(R.string.settings_operation_failed)
                        return@launch
                    }
                }
                finishOnboarding()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showMessage(R.string.settings_operation_failed)
            } finally {
                busy = false
                render()
            }
        }
    }

    private fun restoreBackup(uri: Uri) {
        if (busy) return
        busy = true
        render()
        lifecycleScope.launch {
            try {
                val backup = container.csvBackupManager
                if (backup.hasLocalData()) {
                    showMessage(R.string.settings_restore_not_empty)
                } else {
                    val count = backup.restore(uri)
                    Toast.makeText(
                        this@OnboardingActivity,
                        getString(R.string.csv_backup_restore_success, count),
                        Toast.LENGTH_LONG,
                    ).show()
                    finishOnboarding()
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Toast.makeText(
                    this@OnboardingActivity,
                    getString(R.string.csv_backup_restore_error, exception.message.orEmpty()),
                    Toast.LENGTH_LONG,
                ).show()
            } finally {
                busy = false
                render()
            }
        }
    }

    private fun hideKeyboard() {
        val manager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        manager.hideSoftInputFromWindow(binding.inputInitialLimit.windowToken, 0)
        binding.inputInitialLimit.clearFocus()
    }

    private fun showMessage(message: Int) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun finishOnboarding() {
        container.preferences.onboardingComplete = true
        openHome()
    }

    private fun openHome() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        finish()
    }

    private companion object {
        const val KEY_STEP = "onboarding_step"
        const val KEY_BUDGET = "onboarding_budget"
    }
}
