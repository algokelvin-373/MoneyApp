package com.kelvinht.moneylife.presentation.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.kelvinht.moneylife.MoneyLifeApplication
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.core.util.DateUtils
import com.kelvinht.moneylife.databinding.ActivitySettingsBinding
import com.kelvinht.moneylife.domain.model.DailyBudget
import com.kelvinht.moneylife.notification.DailyExpenseNotificationScheduler
import com.kelvinht.moneylife.presentation.privacy.PrivacyPolicyActivity
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.time.LocalTime
import java.util.Date

class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private val container get() = (application as MoneyLifeApplication).container

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) showMessage(R.string.settings_notification_permission)
        }

    private val storagePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) exportBackup() else showMessage(R.string.csv_backup_storage_permission_required)
        }

    private val backupPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) confirmRestore(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.buttonBack.setOnClickListener { finish() }
        if (savedInstanceState == null) {
            lifecycleScope.launch {
                binding.inputDailyLimit.setText(container.getDailyLimit(DateUtils.todayKey()).toString())
            }
        }
        binding.buttonSaveLimit.setOnClickListener { saveLimit() }
        renderReminder()
        binding.switchReminder.setOnCheckedChangeListener { _, checked ->
            val preferences = container.preferences
            preferences.saveReminder(preferences.reminderSettings().copy(enabled = checked))
            DailyExpenseNotificationScheduler.scheduleNext(this)
            binding.buttonReminderTime.isEnabled = checked
            if (checked) requestNotificationPermission()
        }
        binding.buttonReminderTime.setOnClickListener { chooseReminderTime() }
        binding.buttonBackup.setOnClickListener {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                exportBackup()
            }
        }
        binding.buttonRestore.setOnClickListener { backupPicker.launch(arrayOf("*/*")) }
        binding.buttonPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }
        binding.buttonAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshBackupStatus()
    }

    private fun saveLimit() {
        val limit = binding.inputDailyLimit.text.toString().trim().toLongOrNull()
        if (limit == null || !DailyBudget.isSupportedLimit(limit)) {
            binding.inputDailyLimit.error = getString(R.string.custom_limit_invalid)
            return
        }
        binding.buttonSaveLimit.isEnabled = false
        lifecycleScope.launch {
            try {
                val saved = container.changeCurrentLimit(limit)
                showMessage(if (saved) R.string.settings_limit_saved else R.string.settings_operation_failed)
            } catch (exception: Exception) {
                showMessage(R.string.settings_operation_failed)
            } finally {
                binding.buttonSaveLimit.isEnabled = true
            }
        }
    }

    private fun renderReminder() {
        val reminder = container.preferences.reminderSettings()
        binding.switchReminder.isChecked = reminder.enabled
        binding.buttonReminderTime.isEnabled = reminder.enabled
        binding.buttonReminderTime.text = getString(R.string.settings_reminder_time_format, reminder.time.toString())
    }

    private fun chooseReminderTime() {
        val reminder = container.preferences.reminderSettings()
        TimePickerDialog(
            this,
            { _, hour, minute ->
                container.preferences.saveReminder(reminder.copy(time = LocalTime.of(hour, minute)))
                DailyExpenseNotificationScheduler.scheduleNext(this)
                renderReminder()
            },
            reminder.time.hour,
            reminder.time.minute,
            true,
        ).show()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun exportBackup() {
        binding.buttonBackup.isEnabled = false
        lifecycleScope.launch {
            try {
                if (container.csvBackupManager.hasLocalData()) {
                    container.csvBackupManager.exportSnapshot(DateUtils.todayKey())
                    showMessage(R.string.settings_backup_saved)
                } else {
                    showMessage(R.string.settings_backup_empty)
                }
            } catch (exception: Exception) {
                showMessage(R.string.settings_operation_failed)
            } finally {
                binding.buttonBackup.isEnabled = true
                refreshBackupStatus()
            }
        }
    }

    private fun refreshBackupStatus() {
        lifecycleScope.launch {
            val backupInfo = runCatching { container.csvBackupManager.getBackupInfo() }.getOrNull()
            binding.textBackupStatus.text =
                if (backupInfo == null) {
                    getString(R.string.settings_backup_not_found)
                } else {
                    val lastModified =
                        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(Date(backupInfo.lastModifiedMillis))
                    val size =
                        android.text.format.Formatter.formatShortFileSize(
                            this@SettingsActivity,
                            backupInfo.sizeBytes,
                        )
                    getString(R.string.settings_backup_last_saved, lastModified, size)
                }
        }
    }

    private fun confirmRestore(uri: Uri) {
        AlertDialog.Builder(this)
            .setTitle(R.string.csv_backup_restore_title)
            .setMessage(R.string.settings_restore_warning)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.csv_backup_restore_action) { _, _ -> restore(uri) }
            .show()
    }

    private fun restore(uri: Uri) {
        binding.buttonRestore.isEnabled = false
        lifecycleScope.launch {
            try {
                if (container.csvBackupManager.hasLocalData()) {
                    showMessage(R.string.settings_restore_not_empty)
                } else {
                    val count = container.csvBackupManager.restore(uri)
                    binding.inputDailyLimit.setText(container.getDailyLimit(DateUtils.todayKey()).toString())
                    Toast.makeText(
                        this@SettingsActivity,
                        getString(R.string.csv_backup_restore_success, count),
                        Toast.LENGTH_LONG,
                    ).show()
                }
            } catch (exception: Exception) {
                showMessage(R.string.settings_operation_failed)
            } finally {
                binding.buttonRestore.isEnabled = true
            }
        }
    }

    private fun showMessage(message: Int) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
