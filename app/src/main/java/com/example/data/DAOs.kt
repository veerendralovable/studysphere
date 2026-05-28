package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySphereDao {
    
    // --- User Progress Queries ---
    @Query("SELECT * FROM user_progress WHERE id = :id LIMIT 1")
    fun getUserProgressFlow(id: String = "local_user"): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = :id LIMIT 1")
    suspend fun getUserProgress(id: String = "local_user"): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProgress(userProgress: UserProgressEntity)

    @Update
    suspend fun updateUserProgress(userProgress: UserProgressEntity)

    // Select all simulated users to show in leaderboards / user management
    @Query("SELECT * FROM user_progress ORDER BY xp DESC")
    fun getAllUsersFlow(): Flow<List<UserProgressEntity>>

    @Query("SELECT * FROM user_progress ORDER BY xp DESC")
    suspend fun getAllUsers(): List<UserProgressEntity>

    // --- Study Room Queries ---
    @Query("SELECT * FROM study_rooms WHERE isSystemDeleted = 0")
    fun getAllRoomsFlow(): Flow<List<StudyRoomEntity>>

    @Query("SELECT * FROM study_rooms WHERE isSystemDeleted = 0")
    suspend fun getAllRoomsDirect(): List<StudyRoomEntity>

    @Query("SELECT * FROM study_rooms WHERE id = :roomId LIMIT 1")
    suspend fun getRoomById(roomId: String): StudyRoomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: StudyRoomEntity)

    @Update
    suspend fun updateRoom(room: StudyRoomEntity)

    @Query("DELETE FROM study_rooms WHERE id = :roomId")
    suspend fun deleteRoomPermanently(roomId: String)

    // --- Room Messages Queries ---
    @Query("SELECT * FROM room_messages WHERE roomId = :roomId ORDER BY timestamp ASC")
    fun getMessagesForRoomFlow(roomId: String): Flow<List<RoomMessageEntity>>

    @Query("SELECT * FROM room_messages WHERE roomId = :roomId ORDER BY timestamp ASC")
    suspend fun getMessagesForRoomDirect(roomId: String): List<RoomMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: RoomMessageEntity)

    @Query("DELETE FROM room_messages WHERE roomId = :roomId")
    suspend fun clearMessagesForRoom(roomId: String)

    // --- Productivity Session History ---
    @Query("SELECT * FROM productivity_sessions ORDER BY timestamp DESC")
    fun getProductivitySessionsFlow(): Flow<List<ProductivitySessionEntity>>

    @Query("SELECT * FROM productivity_sessions ORDER BY timestamp DESC")
    suspend fun getProductivitySessionsDirect(): List<ProductivitySessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ProductivitySessionEntity)

    // --- Admin Audit Logs ---
    @Query("SELECT * FROM admin_audit_logs ORDER BY timestamp DESC")
    fun getAuditLogsFlow(): Flow<List<AdminAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AdminAuditLogEntity)

    // --- Community Updates Queries ---
    @Query("SELECT * FROM community_updates ORDER BY timestamp DESC")
    fun getAllCommunityUpdatesFlow(): Flow<List<CommunityUpdateEntity>>

    @Query("SELECT * FROM community_updates ORDER BY timestamp DESC")
    suspend fun getAllCommunityUpdatesDirect(): List<CommunityUpdateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityUpdate(update: CommunityUpdateEntity)

    @Update
    suspend fun updateCommunityUpdate(update: CommunityUpdateEntity)

    // --- Study Tasks Queries ---
    @Query("SELECT * FROM study_tasks WHERE roomId = :roomId ORDER BY timestamp ASC")
    fun getTasksForRoomFlow(roomId: String): Flow<List<StudyTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTaskEntity)

    @Update
    suspend fun updateTask(task: StudyTaskEntity)

    @Query("DELETE FROM study_tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Int)

    @Query("DELETE FROM study_tasks WHERE roomId = :roomId")
    suspend fun clearTasksForRoom(roomId: String)
}
