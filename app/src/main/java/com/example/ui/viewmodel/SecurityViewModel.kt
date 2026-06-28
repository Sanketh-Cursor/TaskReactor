package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.repository.SecurityRepository
import kotlinx.coroutines.flow.StateFlow

class SecurityViewModel(private val securityRepository: SecurityRepository) : ViewModel() {
    val isLocked: StateFlow<Boolean> = securityRepository.isLocked

    fun isPinEnabled(): Boolean = securityRepository.isPinEnabled()

    fun savePin(pin: String) {
        securityRepository.savePin(pin)
    }

    fun disablePin() {
        securityRepository.setPinEnabled(false)
    }

    fun verifyPin(pin: String): Boolean {
        return securityRepository.verifyPin(pin)
    }

    fun isBiometricEnabled(): Boolean = securityRepository.isBiometricEnabled()

    fun setBiometricEnabled(enabled: Boolean) {
        securityRepository.setBiometricEnabled(enabled)
    }

    fun getAutoLockDurationSeconds(): Int = securityRepository.getAutoLockDurationSeconds()

    fun setAutoLockDurationSeconds(seconds: Int) {
        securityRepository.setAutoLockDurationSeconds(seconds)
    }

    fun lock() {
        securityRepository.lock()
    }

    fun unlock() {
        securityRepository.unlock()
    }

    fun onAppEnteredBackground() {
        securityRepository.onAppEnteredBackground()
    }

    fun onAppEnteredForeground() {
        securityRepository.onAppEnteredForeground()
    }
}
