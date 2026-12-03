package com.example.hsklockscreen

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var levelCheckboxes: Map<Int, CheckBox>
    private lateinit var etIntervalMinutes: EditText
    private lateinit var btnStartUpdate: Button
    private lateinit var btnStop: Button
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        levelCheckboxes = mapOf(
            1 to findViewById(R.id.cbHsk1),
            2 to findViewById(R.id.cbHsk2),
            3 to findViewById(R.id.cbHsk3),
            4 to findViewById(R.id.cbHsk4),
            5 to findViewById(R.id.cbHsk5)
        )
        etIntervalMinutes = findViewById(R.id.etIntervalMinutes)
        btnStartUpdate = findViewById(R.id.btnStartUpdate)
        btnStop = findViewById(R.id.btnStop)
        tvStatus = findViewById(R.id.tvStatus)

        restorePreferences()
        observeWorkStatus()

        btnStartUpdate.setOnClickListener { startOrUpdateRotation() }
        btnStop.setOnClickListener { stopRotation() }
    }

    private fun restorePreferences() {
        val prefs = getSharedPreferences(WordUpdateWorker.PREFS_NAME, Context.MODE_PRIVATE)
        val savedLevels = prefs.getStringSet(WordUpdateWorker.KEY_LEVELS, setOf("1")) ?: setOf("1")
        levelCheckboxes.forEach { (level, checkBox) ->
            checkBox.isChecked = level.toString() in savedLevels
        }

        val savedInterval = prefs.getLong(
            WordUpdateWorker.KEY_INTERVAL_MINUTES,
            WordUpdateWorker.DEFAULT_INTERVAL_MINUTES
        ).coerceAtLeast(WordUpdateWorker.MIN_INTERVAL_MINUTES)
        etIntervalMinutes.setText(savedInterval.toString())
    }

    private fun observeWorkStatus() {
        WorkManager.getInstance(this)
            .getWorkInfosForUniqueWorkLiveData(WordUpdateWorker.UNIQUE_WORK_NAME)
            .observe(this) { workInfos ->
                val isActive = workInfos.any { info ->
                    info.state == WorkInfo.State.ENQUEUED ||
                        info.state == WorkInfo.State.RUNNING ||
                        info.state == WorkInfo.State.BLOCKED
                }
                tvStatus.setText(
                    if (isActive) R.string.status_active else R.string.status_idle
                )
            }
    }

    private fun startOrUpdateRotation() {
        val selectedLevels = levelCheckboxes
            .filterValues { it.isChecked }
            .keys
            .map { it.toString() }
            .toSet()

        if (selectedLevels.isEmpty()) {
            Toast.makeText(this, R.string.toast_select_level, Toast.LENGTH_SHORT).show()
            return
        }

        val parsedInterval = etIntervalMinutes.text.toString().trim().toLongOrNull()
            ?: WordUpdateWorker.DEFAULT_INTERVAL_MINUTES
        val intervalMinutes = parsedInterval.coerceAtLeast(WordUpdateWorker.MIN_INTERVAL_MINUTES)
        if (etIntervalMinutes.text.toString().trim() != intervalMinutes.toString()) {
            etIntervalMinutes.setText(intervalMinutes.toString())
        }

        getSharedPreferences(WordUpdateWorker.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(WordUpdateWorker.KEY_LEVELS, HashSet(selectedLevels))
            .putLong(WordUpdateWorker.KEY_INTERVAL_MINUTES, intervalMinutes)
            .apply()

        val workManager = WorkManager.getInstance(this)
        val periodicRequest = PeriodicWorkRequestBuilder<WordUpdateWorker>(
            intervalMinutes,
            TimeUnit.MINUTES
        ).build()

        workManager.enqueueUniquePeriodicWork(
            WordUpdateWorker.UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicRequest
        )

        val immediateRequest = OneTimeWorkRequestBuilder<WordUpdateWorker>().build()
        workManager.enqueue(immediateRequest)

        Toast.makeText(
            this,
            getString(R.string.toast_started, intervalMinutes.toInt()),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun stopRotation() {
        WorkManager.getInstance(this).cancelUniqueWork(WordUpdateWorker.UNIQUE_WORK_NAME)
        Toast.makeText(this, R.string.toast_stopped, Toast.LENGTH_SHORT).show()
    }
}
