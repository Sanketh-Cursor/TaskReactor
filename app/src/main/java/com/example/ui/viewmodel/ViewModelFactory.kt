package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.AppContainer

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(TaskViewModel::class.java) -> {
                TaskViewModel(container.taskRepository, container.habitRepository) as T
            }
            modelClass.isAssignableFrom(GymViewModel::class.java) -> {
                GymViewModel(container.gymRepository) as T
            }
            modelClass.isAssignableFrom(OfficeViewModel::class.java) -> {
                OfficeViewModel(container.officeRepository) as T
            }
            modelClass.isAssignableFrom(NotesViewModel::class.java) -> {
                NotesViewModel(container.notesRepository) as T
            }
            modelClass.isAssignableFrom(SecurityViewModel::class.java) -> {
                SecurityViewModel(container.securityRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
