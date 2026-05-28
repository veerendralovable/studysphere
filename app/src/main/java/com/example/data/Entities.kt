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
    val selectedAmbience: String = "None",
    
    // Additional Profile, Habits & Social properties from Research phase
    val email: String = "",
    val password: String = "",
    val bio: String = "Cozy focus learner on StudySphere! 🪐",
    val subjects: String = "General Study, Computer Science, MCAT Prep",
    val habits: String = "Early Morning Rituals, Pomodoro Blocks, Focus Sprints",
    val goals: String = "Study 2 hours every single day",
    val followingCount: Int = 12,
    val followersCount: Int = 8,
    val subscriptionPlan: String = "Free Tier", // "Free Tier", "Focus Pro", "Institution Gold"
    val followedUsers: String = "" // Comma-separated list of user IDs we are following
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
    val isSystemDeleted: Boolean = false,
    val creatorUsername: String = "System",
    val examMode: Boolean = false,
    val cameraRule: String = "Camera Optional" // "Camera On", "Camera Optional"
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

@Entity(tableName = "community_updates")
data class CommunityUpdateEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val university: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val badgeEarned: String? = null
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomId: String, // Which room this task is created in
    val taskText: String,
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

