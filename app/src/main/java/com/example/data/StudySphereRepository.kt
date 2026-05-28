package com.example.data

import kotlinx.coroutines.flow.Flow

class StudySphereRepository(private val dao: StudySphereDao) {

    val userProgressFlow: Flow<UserProgressEntity?> = dao.getUserProgressFlow()
    val allUsersFlow: Flow<List<UserProgressEntity>> = dao.getAllUsersFlow()
    val allRoomsFlow: Flow<List<StudyRoomEntity>> = dao.getAllRoomsFlow()
    val sessionsFlow: Flow<List<ProductivitySessionEntity>> = dao.getProductivitySessionsFlow()
    val auditLogsFlow: Flow<List<AdminAuditLogEntity>> = dao.getAuditLogsFlow()
    val allCommunityUpdatesFlow: Flow<List<CommunityUpdateEntity>> = dao.getAllCommunityUpdatesFlow()

    suspend fun getUserProgressDirect(id: String = "local_user"): UserProgressEntity? {
        return dao.getUserProgress(id)
    }

    suspend fun saveUserProgress(progress: UserProgressEntity) {
        dao.insertUserProgress(progress)
    }

    suspend fun insertCommunityUpdate(update: CommunityUpdateEntity) {
        dao.insertCommunityUpdate(update)
    }

    suspend fun updateCommunityUpdate(update: CommunityUpdateEntity) {
        dao.updateCommunityUpdate(update)
    }

    suspend fun createRoom(room: StudyRoomEntity) {
        dao.insertRoom(room)
        addAuditLog("ROOM_CREATED", room.name, "Category: ${room.category}, Focus Target: ${room.targetMinutes}m")
    }

    suspend fun updateRoom(room: StudyRoomEntity) {
        dao.updateRoom(room)
    }

    suspend fun deleteRoom(roomId: String, roomName: String) {
        dao.deleteRoomPermanently(roomId)
        addAuditLog("ROOM_REMOVED", roomName, "Room ID: $roomId removed permanently")
    }

    fun getMessagesForRoom(roomId: String): Flow<List<RoomMessageEntity>> {
        return dao.getMessagesForRoomFlow(roomId)
    }

    suspend fun addMessage(message: RoomMessageEntity) {
        dao.insertMessage(message)
    }

    suspend fun clearRoomMessages(roomId: String) {
        dao.clearMessagesForRoom(roomId)
    }

    suspend fun recordSession(session: ProductivitySessionEntity) {
        dao.insertSession(session)
    }

    suspend fun addAuditLog(action: String, target: String, details: String) {
        dao.insertAuditLog(
            AdminAuditLogEntity(
                action = action,
                target = target,
                details = details
            )
        )
    }

    suspend fun saveAllUsers(users: List<UserProgressEntity>) {
        users.forEach { dao.insertUserProgress(it) }
    }

    fun getTasksForRoom(roomId: String): Flow<List<StudyTaskEntity>> {
        return dao.getTasksForRoomFlow(roomId)
    }

    suspend fun addTask(task: StudyTaskEntity) {
        dao.insertTask(task)
    }

    suspend fun updateTask(task: StudyTaskEntity) {
        dao.updateTask(task)
    }

    suspend fun deleteTask(taskId: Int) {
        dao.deleteTask(taskId)
    }

    suspend fun clearTasksForRoom(roomId: String) {
        dao.clearTasksForRoom(roomId)
    }
}
