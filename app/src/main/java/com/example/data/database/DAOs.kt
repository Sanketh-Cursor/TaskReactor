package com.example.data.database

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalItemDao {
    @Query("SELECT * FROM goal_items ORDER BY dueDate ASC, priority DESC")
    fun getAllItems(): Flow<List<GoalItem>>

    @Query("SELECT * FROM goal_items WHERE type = :type ORDER BY dueDate ASC")
    fun getItemsByType(type: String): Flow<List<GoalItem>>

    @Query("SELECT * FROM goal_items WHERE id = :id")
    suspend fun getItemById(id: Int): GoalItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: GoalItem): Long

    @Update
    suspend fun update(item: GoalItem)

    @Delete
    suspend fun delete(item: GoalItem)

    @Query("DELETE FROM goal_items WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM goal_items WHERE dueDate BETWEEN :start AND :end ORDER BY dueDate ASC")
    fun getItemsForDateRange(start: Long, end: Long): Flow<List<GoalItem>>

    @Query("SELECT * FROM goal_items WHERE status IN ('Not Started', 'In Progress') AND type != 'Gym' AND type != 'Office'")
    suspend fun getAllUnfinishedItems(): List<GoalItem>
}

@Dao
interface GymDao {
    @Query("SELECT * FROM gym_sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<GymSession>>

    @Query("SELECT * FROM gym_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Int): GymSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: GymSession): Long

    @Query("DELETE FROM gym_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Int)

    @Query("SELECT * FROM gym_exercises WHERE sessionId = :sessionId")
    suspend fun getExercisesForSession(sessionId: Int): List<GymExercise>

    @Query("SELECT * FROM gym_exercises WHERE sessionId = :sessionId")
    fun getExercisesForSessionFlow(sessionId: Int): Flow<List<GymExercise>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: GymExercise): Long

    @Query("DELETE FROM gym_exercises WHERE sessionId = :sessionId")
    suspend fun deleteExercisesForSession(sessionId: Int)

    @Query("SELECT * FROM gym_exercises")
    fun getAllExercises(): Flow<List<GymExercise>>
}

@Dao
interface OfficeDao {
    @Query("SELECT * FROM office_attendance ORDER BY date DESC")
    fun getAllAttendance(): Flow<List<OfficeAttendance>>

    @Query("SELECT * FROM office_attendance WHERE date = :date LIMIT 1")
    suspend fun getAttendanceForDate(date: String): OfficeAttendance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: OfficeAttendance)

    @Query("DELETE FROM office_attendance WHERE date = :date")
    suspend fun deleteAttendanceByDate(date: String)
}

@Dao
interface NotesDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, createdAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Int): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface HabitLogDao {
    @Query("SELECT * FROM habit_completion_logs WHERE itemId = :itemId ORDER BY date DESC")
    fun getLogsForHabit(itemId: Int): Flow<List<HabitCompletionLog>>

    @Query("SELECT * FROM habit_completion_logs WHERE date = :date")
    fun getLogsForDate(date: String): Flow<List<HabitCompletionLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: HabitCompletionLog)

    @Delete
    suspend fun delete(log: HabitCompletionLog)

    @Query("DELETE FROM habit_completion_logs WHERE itemId = :itemId AND date = :date")
    suspend fun deleteLogForHabitOnDate(itemId: Int, date: String)
}

@Dao
interface CarryForwardDao {
    @Query("SELECT * FROM carry_forward_history ORDER BY id DESC")
    fun getAllHistory(): Flow<List<CarryForwardHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: CarryForwardHistory)
}
