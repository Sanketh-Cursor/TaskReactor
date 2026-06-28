package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        GoalItem::class,
        GymSession::class,
        GymExercise::class,
        OfficeAttendance::class,
        NoteEntity::class,
        HabitCompletionLog::class,
        CarryForwardHistory::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TaskReactorDatabase : RoomDatabase() {
    abstract val goalItemDao: GoalItemDao
    abstract val gymDao: GymDao
    abstract val officeDao: OfficeDao
    abstract val notesDao: NotesDao
    abstract val habitLogDao: HabitLogDao
    abstract val carryForwardDao: CarryForwardDao

    companion object {
        @Volatile
        private var INSTANCE: TaskReactorDatabase? = null

        fun getDatabase(context: Context): TaskReactorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TaskReactorDatabase::class.java,
                    "task_reactor_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
