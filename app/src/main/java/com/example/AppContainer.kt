package com.example

import android.content.Context
import com.example.data.database.TaskReactorDatabase
import com.example.data.repository.*

interface AppContainer {
    val taskRepository: TaskRepository
    val gymRepository: GymRepository
    val officeRepository: OfficeRepository
    val notesRepository: NotesRepository
    val habitRepository: HabitRepository
    val securityRepository: SecurityRepository
}

class AppDataContainer(private val context: Context) : AppContainer {
    private val database: TaskReactorDatabase by lazy {
        TaskReactorDatabase.getDatabase(context)
    }

    override val taskRepository: TaskRepository by lazy {
        TaskRepository(database.goalItemDao, database.carryForwardDao)
    }

    override val gymRepository: GymRepository by lazy {
        GymRepository(database.gymDao)
    }

    override val officeRepository: OfficeRepository by lazy {
        OfficeRepository(context, database.officeDao)
    }

    override val notesRepository: NotesRepository by lazy {
        NotesRepository(database.notesDao)
    }

    override val habitRepository: HabitRepository by lazy {
        HabitRepository(database.habitLogDao)
    }

    override val securityRepository: SecurityRepository by lazy {
        SecurityRepository(context)
    }
}
