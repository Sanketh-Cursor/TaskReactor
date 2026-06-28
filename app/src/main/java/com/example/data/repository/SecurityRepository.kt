package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.security.MessageDigest

class SecurityRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("task_reactor_security_prefs", Context.MODE_PRIVATE)

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked

    private var backgroundTimestamp: Long = 0L

    init {
        // Cold boot lock-check
        if (isPinEnabled()) {
            _isLocked.value = true
        }
    }

    fun isPinEnabled(): Boolean {
        return prefs.getBoolean("pin_enabled", false)
    }

    fun setPinEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("pin_enabled", enabled).apply()
        if (!enabled) {
            _isLocked.value = false
        }
    }

    fun getPinHash(): String {
        return prefs.getString("pin_hash", "") ?: ""
    }

    fun savePin(pin: String) {
        val hash = hashString(pin)
        prefs.edit().putString("pin_hash", hash).apply()
        setPinEnabled(true)
    }

    fun verifyPin(pin: String): Boolean {
        val hash = hashString(pin)
        val matches = hash == getPinHash()
        if (matches) {
            _isLocked.value = false
        }
        return matches
    }

    fun isBiometricEnabled(): Boolean {
        return prefs.getBoolean("biometric_enabled", false)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
    }

    fun getAutoLockDurationSeconds(): Int {
        return prefs.getInt("auto_lock_duration", 60) // standard default 1 minute (60s)
    }

    fun setAutoLockDurationSeconds(seconds: Int) {
        prefs.edit().putInt("auto_lock_duration", seconds).apply()
    }

    fun lock() {
        if (isPinEnabled()) {
            _isLocked.value = true
        }
    }

    fun unlock() {
        _isLocked.value = false
    }

    fun onAppEnteredBackground() {
        backgroundTimestamp = System.currentTimeMillis()
    }

    fun onAppEnteredForeground() {
        if (isPinEnabled()) {
            val elapsedSeconds = (System.currentTimeMillis() - backgroundTimestamp) / 1000
            val autoLockLimit = getAutoLockDurationSeconds()
            if (elapsedSeconds >= autoLockLimit) {
                _isLocked.value = true
            }
        }
    }

    private fun hashString(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
