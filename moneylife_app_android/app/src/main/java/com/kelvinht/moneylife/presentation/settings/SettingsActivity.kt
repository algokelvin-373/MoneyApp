package com.kelvinht.moneylife.presentation.settings

import android.Manifest
import android.app.NotificationManager
import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.kelvinht.moneylife.MoneyLifeApplication
import com.kelvinht.moneylife.R
import com.kelvinht.moneylife.core.format.RupiahFormatter
import com.kelvinht.moneylife.core.util.DateUtils
import com.kelvinht.moneylife.databinding.ActivitySettingsBinding
import com.kelvinht.moneylife.domain.model.DailyBudget
import com.kelvinht.moneylife.notification.DailyExpenseNotificationScheduler
import com.kelvinht.moneylife.notification.DailyExpenseNotifier
import com.kelvinht.moneylife.presentation.privacy.PrivacyPolicyActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.time.LocalTime
import java.util.Date

class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private val container get() = (application as MoneyLifeApplication).container
    private var dataBusy = false
    private var limitReady = false

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) showMessage(R.string.settings_notification_permission)
            renderNotificationStatus()
        }

    private val storagePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) confirmBackup() else showMessage(R.string.csv_backup_storage_permission_required)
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
        limitReady = savedInstanceState != null
        renderDataControls()
        if (savedInstanceState == null) loadCurrentLimit()
        bindBudgetPresets()
        binding.inputDailyLimit.doAfterTextChanged { renderBudgetSelection() }
        renderBudgetSelection()
        binding.buttonSaveLimit.setOnClickListener { saveLimit() }
        renderReminder()
        binding.switchReminder.setOnCheckedChangeListener { _, checked ->
            val preferences = container.preferences
            preferences.saveReminder(preferences.reminderSettings().copy(enabled = checked))
            DailyExpenseNotificationScheduler.scheduleNext(this)
            binding.buttonReminderTime.isEnabled = checked
            if (checked) requestNotificationPermission()
            renderNotificationStatus()
        }
        binding.buttonReminderTime.setOnClickListener { chooseReminderTime() }
        binding.buttonNotificationSettings.setOnClickListener { openNotificationSettings() }
        binding.buttonBackup.setOnClickListener {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                confirmBackup()
            }
        }
        binding.buttonRestore.setOnClickListener { backupPicker.launch(arrayOf("*/*")) }
        binding.buttonRefreshBackup.setOnClickListener { refreshBackupStatus() }
        binding.buttonPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }
        binding.buttonAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        renderNotificationStatus()
        refreshBackupStatus()
    }

    private fun loadCurrentLimit() {
        lifecycleScope.launch {
            try {
                binding.inputDailyLimit.setText(container.getDailyLimit(DateUtils.todayKey()).toString())
                limitReady = true
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showMessage(R.string.settings_operation_failed)
                // Allow a new, explicitly entered value even if reading the old value failed.
                limitReady = true
            } finally {
                renderDataControls()
            }
        }
    }

    private fun budgetButtons() =
        listOf(
            binding.buttonBudget50,
            binding.buttonBudget100,
            binding.buttonBudget150,
            binding.buttonBudget200,
        )

    private fun bindBudgetPresets() {
        budgetButtons().zip(DailyBudget.DAILY_LIMIT_OPTIONS).forEach { (button, limit) ->
            button.text = RupiahFormatter.format(limit)
            button.setOnClickListener {
                binding.inputDailyLimit.setText(limit.toString())
                binding.inputDailyLimit.error = null
            }
        }
    }

    private fun renderBudgetSelection() {
        val limit = SettingsPolicy.parseLimit(binding.inputDailyLimit.text.toString())
        budgetButtons().zip(DailyBudget.DAILY_LIMIT_OPTIONS).forEach { (button, preset) ->
            button.isSelected = limit == preset
            ViewCompat.setStateDescription(button, if (button.isSelected) getString(R.string.a11y_selected) else null)
        }
    }

    private fun renderDataControls() {
        val editable = limitReady && !dataBusy
        binding.inputDailyLimit.isEnabled = editable
        budgetButtons().forEach { it.isEnabled = editable }
        binding.buttonSaveLimit.isEnabled = editable
        binding.buttonBackup.isEnabled = !dataBusy
        binding.buttonRestore.isEnabled = !dataBusy
        binding.buttonRefreshBackup.isEnabled = !dataBusy
        binding.progressDataOperation.isVisible = dataBusy
    }

    private fun setDataBusy(busy: Boolean) {
        dataBusy = busy
        renderDataControls()
    }

    private fun saveLimit() {
        if (dataBusy || !limitReady) return
        val limit = SettingsPolicy.parseLimit(binding.inputDailyLimit.text.toString())
        if (limit == null) {
            binding.inputDailyLimit.error = getString(R.string.custom_limit_invalid)
            return
        }
        setDataBusy(true)
        lifecycleScope.launch {
            try {
                val saved = container.changeCurrentLimit(limit)
                if (saved) binding.inputDailyLimit.setText(limit.toString())
                showMessage(if (saved) R.string.settings_limit_saved else R.string.settings_operation_failed)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showMessage(R.string.settings_operation_failed)
            } finally {
                setDataBusy(false)
            }
        }
    }

    private fun renderReminder() {
        val reminder = container.preferences.reminderSettings()
        binding.switchReminder.isChecked = reminder.enabled
        binding.buttonReminderTime.isEnabled = reminder.enabled
        binding.buttonReminderTime.text = getString(R.string.settings_reminder_time_format, reminder.time.toString())
        renderNotificationStatus()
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

    private fun renderNotificationStatus() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val channel = manager.getNotificationChannel(DailyExpenseNotifier.CHANNEL_ID)
        val allowed =
            NotificationManagerCompat.from(this).areNotificationsEnabled() &&
                channel?.importance != NotificationManager.IMPORTANCE_NONE
        val status = SettingsPolicy.reminderStatus(container.preferences.reminderSettings().enabled, allowed)
        binding.textNotificationStatus.setText(
            when (status) {
                ReminderStatus.DISABLED -> R.string.settings_notification_disabled
                ReminderStatus.BLOCKED -> R.string.settings_notification_blocked
                ReminderStatus.ACTIVE -> R.string.settings_notification_active
            },
        )
    }

    private fun openNotificationSettings() {
        try {
            startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
            )
        } catch (exception: ActivityNotFoundException) {
            showMessage(R.string.settings_operation_failed)
        }
    }

    private fun confirmBackup() {
        if (dataBusy) return
        AlertDialog.Builder(this)
            .setTitle(R.string.settings_backup)
            .setMessage(R.string.settings_backup_confirm)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.settings_backup) { _, _ -> exportBackup() }
            .show()
    }

    private fun exportBackup() {
        if (dataBusy) return
        setDataBusy(true)
        lifecycleScope.launch {
            try {
                if (container.csvBackupManager.hasLocalData()) {
                    container.csvBackupManager.exportSnapshot(DateUtils.todayKey())
                    showMessage(R.string.settings_backup_saved)
                } else {
                    showMessage(R.string.settings_backup_empty)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showMessage(R.string.settings_operation_failed)
            } finally {
                setDataBusy(false)
                refreshBackupStatus()
            }
        }
    }

    private fun refreshBackupStatus() {
        lifecycleScope.launch {
            val backupInfo =
                try {
                    container.csvBackupManager.getBackupInfo()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    binding.textBackupStatus.setText(R.string.settings_backup_unavailable)
                    return@launch
                }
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
        if (dataBusy) return
        setDataBusy(true)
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
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showMessage(R.string.settings_operation_failed)
            } finally {
                setDataBusy(false)
                refreshBackupStatus()
            }
        }
    }

    private fun showMessage(message: Int) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
