package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.collab.CollabMember
import com.example.collab.LiveCollabEngine
import com.example.data.*
import com.example.services.GeminiService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.random.Random

enum class AppScreen {
    ONBOARDING,
    DASHBOARD,
    STUDY_ROOM,
    ADMIN_CONSOLE
}

enum class TimerState {
    STARTING,
    ACTIVE,
    BREAK,
    FINISHED
}

class StudySphereViewModel(application: Application) : AndroidViewModel(application) {

    private val database = StudySphereDatabase.getDatabase(application)
    private val repository = StudySphereRepository(database.studySphereDao())

    // UI States
    private val _currentScreen = MutableStateFlow(AppScreen.ONBOARDING)
    val currentScreen: StateFlow<AppScreen> = _currentScreen

    val userProgress: StateFlow<UserProgressEntity?> = repository.userProgressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allRooms: StateFlow<List<StudyRoomEntity>> = repository.allRoomsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allUsers: StateFlow<List<UserProgressEntity>> = repository.allUsersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val sessions: StateFlow<List<ProductivitySessionEntity>> = repository.sessionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val auditLogs: StateFlow<List<AdminAuditLogEntity>> = repository.auditLogsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Active Room Specifics
    private val _activeRoom = MutableStateFlow<StudyRoomEntity?>(null)
    val activeRoom: StateFlow<StudyRoomEntity?> = _activeRoom

    private val _messages = MutableStateFlow<List<RoomMessageEntity>>(emptyList())
    val messages: StateFlow<List<RoomMessageEntity>> = _messages

    // Realtime connection state
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline

    private val _isReconnecting = MutableStateFlow(false)
    val isReconnecting: StateFlow<Boolean> = _isReconnecting

    // Live Collab Engine
    private val collabEngine = LiveCollabEngine(
        onNewMessage = { msg ->
            if (_isOnline.value) {
                viewModelScope.launch { repository.addMessage(msg) }
            }
        },
        onParticipantCountChanged = { roomId, count ->
            if (_isOnline.value) {
                viewModelScope.launch {
                    _activeRoom.value?.let { room ->
                        val updated = room.copy(activeMembersCount = count)
                        _activeRoom.value = updated
                        repository.updateRoom(updated)
                    }
                }
            }
        }
    )
    val collabMembers: StateFlow<List<CollabMember>> = collabEngine.members

    // Focus Timer State
    private val _timerSecondsRemaining = MutableStateFlow(1500) // 25 mins default
    val timerSecondsRemaining: StateFlow<Int> = _timerSecondsRemaining

    private val _timerState = MutableStateFlow(TimerState.STARTING)
    val timerState: StateFlow<TimerState> = _timerState

    private val _customFocusGoal = MutableStateFlow("Focus on my current task")
    val customFocusGoal: StateFlow<String> = _customFocusGoal

    // Sound Ambience
    private val _ambienceTrack = MutableStateFlow("None")
    val ambienceTrack: StateFlow<String> = _ambienceTrack

    private val _isAmbiencePlaying = MutableStateFlow(false)
    val isAmbiencePlaying: StateFlow<Boolean> = _isAmbiencePlaying

    // AI Insight
    private val _aiInsight = MutableStateFlow<String>("Establish a cozy environment and click the Coach tab for custom motivational insights.")
    val aiInsight: StateFlow<String> = _aiInsight

    private val _isLoadingInsight = MutableStateFlow(false)
    val isLoadingInsight: StateFlow<Boolean> = _isLoadingInsight

    // Supabase Synchronization State
    private val _supabaseSyncState = MutableStateFlow(com.example.services.SupabaseSyncState.IDLE)
    val supabaseSyncState: StateFlow<com.example.services.SupabaseSyncState> = _supabaseSyncState

    private val _supabaseSyncSummary = MutableStateFlow<com.example.services.SyncSummary?>(null)
    val supabaseSyncSummary: StateFlow<com.example.services.SyncSummary?> = _supabaseSyncSummary

    private val _supabaseLogs = MutableStateFlow<List<String>>(emptyList())
    val supabaseLogs: StateFlow<List<String>> = _supabaseLogs

    private val _supabaseProgressMessage = MutableStateFlow("")
    val supabaseProgressMessage: StateFlow<String> = _supabaseProgressMessage

    // Countdown Timer Dispatcher Job
    private var timerJob: Job? = null

    init {
        setupDefaultData()
        syncWithSupabase()
    }

    private fun setupDefaultData() {
        viewModelScope.launch(Dispatchers.IO) {
            // Check if default study rooms exist, if not pre-seed them
            val dbRooms = database.studySphereDao().getAllRoomsFlow().firstOrNull() ?: emptyList()
            if (dbRooms.isEmpty()) {
                val seedRooms = listOf(
                    StudyRoomEntity("room_global_1", "Global Deep Work", "Public", "", "A high-focus sanctuary for students worldwide. Silent, heads-down room.", 8, 25, true, null),
                    StudyRoomEntity("room_univ_stanford", "Stanford Cardinal Hall", "University", "", "Exclusive focus hall for Stanford University students. Exam season focus.", 4, 50, true, "Stanford University"),
                    StudyRoomEntity("room_tech_chem", "Organic Chemistry Exam Prep", "Exam Prep", "", "Preparing together for Chemistry board exams and MCATs.", 3, 45, true, null),
                    StudyRoomEntity("room_subject_code", "Algorithms & LeetCode Practice", "Subject-specific", "", "Solving advanced data structures. Pair pomodoros.", 5, 30, true, null),
                    StudyRoomEntity("room_private_xyz", "Trio Hackers Cave (Secret)", "Private", "CODE44", "Private sprint room for project submissions.", 1, 60, false, null)
                )
                seedRooms.forEach { repository.createRoom(it) }

                // Seed some simulated global student profiles for leaderboards
                val mockStudents = listOf(
                    UserProgressEntity("user_alice", "Alice Chen", "Stanford University", 1240, 5, 14, "Early Bird, Deep Focus Master, Time Lord", "Student", true),
                    UserProgressEntity("user_bob", "Bob McGregor", "MIT", 980, 4, 8, "Coffee Habit, Deep Focus Master", "Student", true),
                    UserProgressEntity("user_yasmin", "Yasmin Al-Sari", "Oxford", 1850, 6, 22, "Early Bird, Deep Focus Master, Ambience Connoisseur, Zenith Warrior", "Student", true),
                    UserProgressEntity("user_yusuf", "Yusuf Demir", "Istanbul Technical", 650, 3, 5, "Early Bird", "Student", true),
                    UserProgressEntity("user_sophia", "Sophia Martinez", "Harvard", 1400, 5, 11, "Zenith Warrior, Time Lord, Early Bird", "Student", true),
                    UserProgressEntity("user_hiro", "Hiro Tanaka", "Tokyo University", 2100, 7, 31, "Early Bird, Deep Focus Master, Ambience Connoisseur, Streak Hero", "Student", true)
                )
                repository.saveAllUsers(mockStudents)
            }
        }
    }

    // Onboarding Actions
    fun completeOnboarding(name: String, university: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val progress = UserProgressEntity(
                username = name,
                university = university,
                xp = 100, // starting bonus
                streak = 1,
                level = 1,
                role = if (name.equals("admin", ignoreCase = true)) "Admin" else "Student",
                onboardingCompleted = true
            )
            repository.saveUserProgress(progress)
            
            // System log inside repository automatically triggered when progress saved or custom audits
            repository.addAuditLog("USER_REGISTERED", name, "Joined StudySphere from $university")
            
            withContext(Dispatchers.Main) {
                _currentScreen.value = AppScreen.DASHBOARD
            }
        }
    }

    // Navigation
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
        if (screen == AppScreen.DASHBOARD) {
            leaveCurrentRoom()
        }
    }

    // Toggle Online/Offline State for Graceful Reconnection Demonstrations
    fun toggleConnectionState() {
        if (_isOnline.value) {
            _isOnline.value = false
            collabEngine.stopSimulation()
            // Log local offline actions
            _messages.value = _messages.value + RoomMessageEntity(
                roomId = _activeRoom.value?.id ?: "",
                senderName = "System",
                message = "🔴 Connection lost. Operating in local cached offline mode.",
                isSystem = true
            )
        } else {
            _isReconnecting.value = true
            viewModelScope.launch {
                delay(1500) // Simulate elegant handshake re-sync
                _isOnline.value = true
                _isReconnecting.value = false
                
                _messages.value = _messages.value + RoomMessageEntity(
                    roomId = _activeRoom.value?.id ?: "",
                    senderName = "System",
                    message = "🟢 Reconnected! Synchronized focus countdowns and XP data safely.",
                    isSystem = true
                )
                _activeRoom.value?.let { room ->
                    collabEngine.startSimulation(room.id)
                }
            }
        }
    }

    // Join and Leave Room
    fun joinRoom(room: StudyRoomEntity) {
        leaveCurrentRoom()
        _activeRoom.value = room
        _timerSecondsRemaining.value = room.targetMinutes * 60
        _timerState.value = TimerState.STARTING
        _customFocusGoal.value = "Read through core syllabus / exam practice cards"

        // Setup live message collecting flow
        viewModelScope.launch {
            repository.getMessagesForRoom(room.id).collectLatest { dbMessages ->
                _messages.value = dbMessages
            }
        }

        // Welcome system message
        sendSystemMessage(room.id, "Welcome to ${room.name}! Deep work mode enabled. Minimize distractions.")

        if (_isOnline.value) {
            collabEngine.startSimulation(room.id)
        }
        _currentScreen.value = AppScreen.STUDY_ROOM
    }

    private fun leaveCurrentRoom() {
        val room = _activeRoom.value
        if (room != null) {
            collabEngine.stopSimulation()
            sendSystemMessage(room.id, "You left the study session")
            _activeRoom.value = null
            _messages.value = emptyList()
            stopTimer()
        }
    }

    fun searchRooms(query: String): List<StudyRoomEntity> {
        val currentRooms = allRooms.value
        if (query.isEmpty()) return currentRooms
        return currentRooms.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.category.contains(query, ignoreCase = true) ||
            it.description.contains(query, ignoreCase = true)
        }
    }

    fun createNewRoom(name: String, category: String, description: String, targetMins: Int, code: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            val progress = repository.getUserProgressDirect()
            val room = StudyRoomEntity(
                id = "room_" + System.currentTimeMillis(),
                name = name,
                category = category,
                description = description,
                targetMinutes = targetMins,
                code = code,
                universityFilter = if (category == "University") progress?.university ?: "Global" else null,
                activeMembersCount = 1
            )
            repository.createRoom(room)
        }
    }

    // Room Chat Messages
    fun sendChatMessage(text: String) {
        val room = _activeRoom.value ?: return
        val progress = userProgress.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val userMsg = RoomMessageEntity(
                roomId = room.id,
                senderName = progress.username,
                message = text,
                isSystem = false
            )
            repository.addMessage(userMsg)

            // Dynamic interaction trigger
            if (text.contains("help", ignoreCase = true) || text.contains("how", ignoreCase = true)) {
                delay(2000)
                collabEngine.forceMemberAction(room.id, "Hey ${progress.username}, we can do it together! Just remember to take pomodoro breaks.")
            }
        }
    }

    private fun sendSystemMessage(roomId: String, text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val sysMsg = RoomMessageEntity(
                roomId = roomId,
                senderName = "System",
                message = text,
                isSystem = true
            )
            repository.addMessage(sysMsg)
        }
    }

    // Timer functions
    fun startTimer() {
        if (_timerState.value == TimerState.ACTIVE) return
        _timerState.value = TimerState.ACTIVE
        
        _activeRoom.value?.let { room ->
            sendSystemMessage(room.id, "Focus Timer Started: Let's achieve dynamic flow!")
        }

        timerJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive && _timerSecondsRemaining.value > 0) {
                delay(1000)
                _timerSecondsRemaining.value -= 1
            }
            if (_timerSecondsRemaining.value == 0) {
                withContext(Dispatchers.Main) {
                    completeFocusSession()
                }
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _timerState.value = TimerState.BREAK
        _activeRoom.value?.let { room ->
            sendSystemMessage(room.id, "Timer Paused for a short stretch break ☕")
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        _timerSecondsRemaining.value = (_activeRoom.value?.targetMinutes ?: 25) * 60
        _timerState.value = TimerState.STARTING
    }

    fun resetTimer() {
        stopTimer()
    }

    fun updateGoal(newGoal: String) {
        _customFocusGoal.value = newGoal
    }

    // complete session & earn XP & streaks!
    private fun completeFocusSession() {
        val room = _activeRoom.value ?: return
        val currentProgress = userProgress.value ?: return
        stopTimer()
        _timerState.value = TimerState.FINISHED

        viewModelScope.launch(Dispatchers.IO) {
            val xpGain = room.targetMinutes * 2 // 2 XP per minute focused
            val newXp = currentProgress.xp + xpGain
            
            // Level logic: every 500 XP = 1 Level
            val newLevel = (newXp / 500) + 1
            val didLevelUp = newLevel > currentProgress.level

            // Manage Streaks
            val newStreak = currentProgress.streak + 1

            // Manage Badges based on accomplishments
            val badgeList = currentProgress.badges.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
            if (newStreak >= 5) badgeList.add("Dedicated Monk")
            if (newXp >= 1000) badgeList.add("Deep Focus Master")
            if (_ambienceTrack.value != "None") badgeList.add("Ambience Connoisseur")
            if (room.targetMinutes >= 45) badgeList.add("Zenith Warrior")

            val updatedProgress = currentProgress.copy(
                xp = newXp,
                level = newLevel,
                streak = newStreak,
                badges = badgeList.joinToString(", ")
            )
            repository.saveUserProgress(updatedProgress)

            // Record completed sessions in history DB
            repository.recordSession(
                ProductivitySessionEntity(
                    roomId = room.id,
                    roomName = room.name,
                    durationMinutes = room.targetMinutes,
                    xpEarned = xpGain
                )
            )

            sendSystemMessage(room.id, "✨ Session Complete! ${currentProgress.username} earned $xpGain XP and hit a $newStreak-day streak!")
            if (didLevelUp) {
                sendSystemMessage(room.id, "🎉 Level Up! ${currentProgress.username} is now Level $newLevel!")
                repository.addAuditLog("LEVEL_UP", currentProgress.username, "Advanced to Level $newLevel")
            }

            // Sync simulation peer updates
            delay(1000)
            collabEngine.forceMemberAction(room.id, "Whoa! Huge respect on finishing that Pomodoro! Gaining XP alongside you.")
        }
    }

    // Custom sound options
    fun setAmbience(track: String) {
        _ambienceTrack.value = track
        _isAmbiencePlaying.value = track != "None"
    }

    fun toggleAmbiencePlayback() {
        if (_ambienceTrack.value != "None") {
            _isAmbiencePlaying.value = !_isAmbiencePlaying.value
        }
    }

    // Dynamic AI Motivation Coach (Gemini API)
    fun fetchAICoachInsight() {
        val progress = userProgress.value ?: return
        val room = _activeRoom.value
        val roomName = room?.name ?: "Personal Reading Corner"
        
        _isLoadingInsight.value = true
        _aiInsight.value = "Analyzing study statistics and synthesizing advice with Gemini AI..."

        viewModelScope.launch {
            val advice = withContext(Dispatchers.IO) {
                GeminiService.generateMotivationalInsight(
                    username = progress.username,
                    university = progress.university,
                    xp = progress.xp,
                    level = progress.level,
                    streak = progress.streak,
                    activeRoom = roomName,
                    currentGoal = _customFocusGoal.value
                )
            }
            _aiInsight.value = advice
            _isLoadingInsight.value = false
        }
    }

    // Role-based admin actions
    fun toggleUserSuspension(username: String, isNowSuspended: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val actorName = userProgress.value?.username ?: "Admin"
            repository.addAuditLog(
                action = if (isNowSuspended) "SUSPEND_USER" else "REINSTATE_USER",
                target = username,
                details = "User action triggers moderation by $actorName"
            )
            // Trigger feedback
            val defaultSystemRoom = _activeRoom.value?.id ?: "room_global_1"
            sendSystemMessage(defaultSystemRoom, "[Admin Notification] Community moderation triggered for participant: $username")
        }
    }

    fun moderateAssignedRole(targetUser: UserProgressEntity, newRole: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedUser = targetUser.copy(role = newRole)
            repository.saveUserProgress(updatedUser)
            repository.addAuditLog(
                action = "ROLE_ASSIGNED",
                target = targetUser.username,
                details = "Role set to $newRole"
            )
        }
    }

    fun moderateRemoveRoom(room: StudyRoomEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            _activeRoom.value?.let { active ->
                if (active.id == room.id) {
                    withContext(Dispatchers.Main) { navigateTo(AppScreen.DASHBOARD) }
                }
            }
            val tombstoned = room.copy(isSystemDeleted = true)
            repository.updateRoom(tombstoned)
            repository.addAuditLog("REMOVE_ROOM", room.name, "Removed by Administrator")
        }
    }

    fun syncWithSupabase() {
        if (_supabaseSyncState.value == com.example.services.SupabaseSyncState.SYNCING) return
        
        _supabaseSyncState.value = com.example.services.SupabaseSyncState.SYNCING
        _supabaseLogs.value = emptyList()
        _supabaseProgressMessage.value = "Starting Cloud Sync..."

        viewModelScope.launch {
            val result = com.example.services.SupabaseService.syncDatabase(database.studySphereDao()) { progressMessage ->
                _supabaseProgressMessage.value = progressMessage
                val timeStamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                _supabaseLogs.value = _supabaseLogs.value + "[$timeStamp] $progressMessage"
            }

            if (result.isSuccess) {
                val summary = result.getOrNull()
                _supabaseSyncSummary.value = summary
                _supabaseSyncState.value = if (com.example.services.SupabaseService.isConfigured()) {
                    com.example.services.SupabaseSyncState.SUCCESS
                } else {
                    com.example.services.SupabaseSyncState.IDLE
                }
                val timeStamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                _supabaseLogs.value = _supabaseLogs.value + "[$timeStamp] [Success] Data synchronized."
            } else {
                _supabaseSyncState.value = com.example.services.SupabaseSyncState.ERROR
                val exception = result.exceptionOrNull()
                _supabaseProgressMessage.value = "Sync Failed: ${exception?.localizedMessage ?: "Unknown Error"}"
                val timeStamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                _supabaseLogs.value = _supabaseLogs.value + "[$timeStamp] [Error] ${exception?.localizedMessage ?: "Connection Timeout"}"
            }
        }
    }
}
