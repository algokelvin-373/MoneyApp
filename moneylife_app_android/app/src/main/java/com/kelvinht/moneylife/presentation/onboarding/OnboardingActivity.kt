package com.kelvinht.moneylife.presentation.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.kelvinht.moneylife.MoneyLifeApplication
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.databinding.ActivityOnboardingBinding
import com.kelvinht.moneylife.domain.model.DailyBudget
import com.kelvinht.moneylife.presentation.home.MainActivity
import kotlinx.coroutines.launch

class OnboardingActivity : AppCompatActivity() {
    private val container get() = (application as MoneyLifeApplication).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (container.preferences.onboardingComplete) {
            openHome()
            return
        }

        val binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.buttonStart.setOnClickListener {
            val input = binding.inputInitialLimit.text.toString().trim()
            val limit = input.toLongOrNull()
            if (input.isNotEmpty() && (limit == null || !DailyBudget.isSupportedLimit(limit))) {
                binding.inputInitialLimit.error = getString(R.string.custom_limit_invalid)
                return@setOnClickListener
            }
            binding.buttonStart.isEnabled = false
            lifecycleScope.launch {
                try {
                    if (limit != null) {
                        // Do not overwrite a pending restore with a new budget.
                        val backup = container.csvBackupManager
                        if (!backup.hasLocalData() && backup.hasBackupFile()) {
                            binding.inputInitialLimit.error = getString(R.string.onboarding_restore_first)
                            return@launch
                        }
                        if (!container.changeCurrentLimit(limit)) {
                            binding.inputInitialLimit.error = getString(R.string.settings_operation_failed)
                            return@launch
                        }
                    }
                    container.preferences.onboardingComplete = true
                    openHome()
                } catch (exception: Exception) {
                    binding.inputInitialLimit.error = getString(R.string.settings_operation_failed)
                } finally {
                    binding.buttonStart.isEnabled = true
                }
            }
        }
    }

    private fun openHome() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        finish()
    }
}
