package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: String = "local_user",
    val username: String,
    val university: String,
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 0,
    val badges: String = "", // Comma-separated list of earned badges
    val role: String = "Student", // "Student", "Admin"
    val onboardingCompleted: Boolean = false,
    val focusGoal: String = "Let's accomplish our goals today!",
    val selectedAmbience: String = "None"
)

@Entity(tableName = "study_rooms")
data class StudyRoomEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // "Public", "University", "Private", "Exam Prep", "Subject-specific"
    val code: String = "", // Used to join private rooms
    val description: String,
    val activeMembersCount: Int = 1,
    val targetMinutes: Int = 25,
    val isPersistent: Boolean = true,
    val universityFilter: String? = null,
    val isSystemDeleted: Boolean = false
)

@Entity(tableName = "room_messages")
data class RoomMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomId: String,
    val senderName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSystem: Boolean = false
)

@Entity(tableName = "productivity_sessions")
data class ProductivitySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomId: String,
    val roomName: String,
    val durationMinutes: Int,
    val xpEarned: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_audit_logs")
data class AdminAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val action: String, // e.g. "SUSPEND_USER", "REMOVE_ROOM", "ROLE_ASSIGNED"
    val target: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
