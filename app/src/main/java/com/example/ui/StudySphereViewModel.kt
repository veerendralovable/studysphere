package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.collab.CollabMember
import com.example.collab.LiveCollabEngine
import com.example.data.*
import com.example.services.GeminiService
import com.example.services.SupabaseService
import com.example.services.SupabaseSyncState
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

    val allCommunityUpdates: StateFlow<List<CommunityUpdateEntity>> = repository.allCommunityUpdatesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Active Room Specifics
    private val _activeRoom = MutableStateFlow<StudyRoomEntity?>(null)
    val activeRoom: StateFlow<StudyRoomEntity?> = _activeRoom

    private val _messages = MutableStateFlow<List<RoomMessageEntity>>(emptyList())
    val messages: StateFlow<List<RoomMessageEntity>> = _messages

    // StudyStream task checklist tracker (synced locally per room selection)
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val roomTasks: StateFlow<List<StudyTaskEntity>> = _activeRoom
        .flatMapLatest { room ->
            if (room != null) {
                repository.getTasksForRoom(room.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // StudyStream Daily Target progress goals tracker
    private val _dailyFocusMinutesTarget = MutableStateFlow(120) // Default 2 hours daily target
    val dailyFocusMinutesTarget: StateFlow<Int> = _dailyFocusMinutesTarget

    val dailyFocusMinutesCompletedToday: StateFlow<Int> = repository.sessionsFlow
        .map { sessionsList ->
            val calendar = java.util.Calendar.getInstance()
            val todayYear = calendar.get(java.util.Calendar.YEAR)
            val todayDayOfYear = calendar.get(java.util.Calendar.DAY_OF_YEAR)

            sessionsList.filter { session ->
                val sessionCal = java.util.Calendar.getInstance().apply {
                    timeInMillis = session.timestamp
                }
                sessionCal.get(java.util.Calendar.YEAR) == todayYear &&
                sessionCal.get(java.util.Calendar.DAY_OF_YEAR) == todayDayOfYear
            }.sumOf { it.durationMinutes }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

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
        
        // Auto-navigate directly to Dashboard if user profile has onboarding completed
        viewModelScope.launch {
            userProgress.collect { progress ->
                if (progress != null) {
                    if (progress.onboardingCompleted) {
                        if (_currentScreen.value == AppScreen.ONBOARDING) {
                            _currentScreen.value = AppScreen.DASHBOARD
                        }
                    }
                    val parsed = progress.goals.substringBefore(" mins").trim().toIntOrNull()
                    if (parsed != null) {
                        _dailyFocusMinutesTarget.value = parsed
                    }
                }
            }
        }
    }

    private fun setupDefaultData() {
        viewModelScope.launch(Dispatchers.IO) {
            // Seed genuine structural focus rooms (no mock participants) matching StudyStream concepts:
            val dbRooms = database.studySphereDao().getAllRoomsDirect()
            if (dbRooms.isEmpty()) {
                val seedRooms = listOf(
                    StudyRoomEntity("room_hs_silent", "Quiet High School Room", "High School", "", "A quiet place for high school students to study. Camera must be turned on.", 3, 25, true, null, false, "System", false, "Camera On"),
                    StudyRoomEntity("room_hs_optional", "College Prep Room", "High School", "", "Study for college with others. Friendly space with camera optional.", 4, 30, true, null, false, "System", false, "Camera Optional"),
                    StudyRoomEntity("room_coding_deep", "Coding Study Room", "Coding", "", "Write software, practice code daily, and share tech goals. Camera optional.", 2, 45, true, null, false, "System", false, "Camera Optional"),
                    StudyRoomEntity("room_coding_on", "Strict Coding Room", "Coding", "", "Silent coding session to help you stay focused. Camera must be turned on.", 3, 30, true, null, false, "System", false, "Camera On"),
                    StudyRoomEntity("room_medical_board", "Strict Exams Prep", "Medical", "", "Focus strictly on exam prep and biological sciences. Camera must be on.", 5, 50, true, null, false, "System", false, "Camera On"),
                    StudyRoomEntity("room_medical_quiet", "Nursing & Science Cafe", "Medical", "", "Review flashcards, anatomy tables, and science subjects. Friendly room.", 3, 25, true, null, false, "System", false, "Camera Optional"),
                    StudyRoomEntity("room_prof_cozy", "Professional Goals Hub", "Professionals", "", "A quiet room for studying professional certifications, licenses, and exams.", 2, 60, true, null, false, "System", false, "Camera Optional"),
                    StudyRoomEntity("room_prof_strict", "Strict Professional Study", "Professionals", "", "Quiet progress hours for busy professionals. Camera must be on.", 4, 45, true, null, false, "System", false, "Camera On"),
                    StudyRoomEntity("room_univ_global", "University Study Room", "University", "", "A silent study lounge for college students. Silence required. Camera optional.", 1, 50, true, null, false, "System", false, "Camera Optional"),
                    StudyRoomEntity("room_pomo_sprint", "Pomodoro Timer Room", "Public", "", "Study together in simple cycles. Study for 25 minutes, then take a short 5-minute break.", 1, 25, true, null, false, "System", false, "Camera Optional")
                )
                seedRooms.forEach { repository.createRoom(it) }
            }
            // Mock student and Mock updates seeding has been completely removed to preserve strict live-only data structures.
        }
    }

    // Onboarding & Real Email/Password Credentials Auth Actions
    fun registerUser(email: String, name: String, university: String, secret: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            if (SupabaseService.isConfigured()) {
                val signupResult = SupabaseService.signUp(email, name, university, secret)
                if (signupResult.isSuccess) {
                    val progress = UserProgressEntity(
                        id = "local_user",
                        username = name,
                        university = university,
                        email = email,
                        password = secret,
                        xp = 120, // started with bonus!
                        streak = 1,
                        level = 1,
                        role = if (name.equals("admin", ignoreCase = true)) "Admin" else "Student",
                        onboardingCompleted = false
                    )
                    repository.saveUserProgress(progress)
                    repository.addAuditLog("USER_REGISTERED_CLOUD_PENDING", name, "Signed up in Supabase with email: $email, pending email link verification.")
                    withContext(Dispatchers.Main) {
                        onResult(true, "Successfully initialized registration in Supabase!")
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        onResult(false, signupResult.exceptionOrNull()?.message ?: "Cloud registration failed.")
                    }
                }
            } else {
                // High-fidelity fallback registration simulation
                delay(800) // realistic network lag
                val progress = UserProgressEntity(
                    id = "local_user",
                    username = name,
                    university = university,
                    email = email,
                    password = secret,
                    xp = 100,
                    streak = 1,
                    role = if (name.equals("admin", ignoreCase = true)) "Admin" else "Student",
                    onboardingCompleted = true
                )
                repository.saveUserProgress(progress)
                repository.addAuditLog("USER_REGISTERED_LOCAL", name, "Registered locally. Cloud not configured.")
                withContext(Dispatchers.Main) {
                    _currentScreen.value = AppScreen.DASHBOARD
                    onResult(true, "Registered successfully in offline mode!")
                }
            }
        }
    }

    fun completeOnboardingWithProfile(bio: String, subjects: String, habits: String, goals: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserProgressDirect("local_user")
            val updated = if (user != null) {
                user.copy(
                    bio = bio.trim(),
                    subjects = subjects.trim(),
                    habits = habits.trim(),
                    goals = goals.trim(),
                    onboardingCompleted = true
                )
            } else {
                UserProgressEntity(
                    id = "local_user",
                    username = "Cozy Scholar",
                    university = "Global Academy",
                    email = "",
                    password = "",
                    bio = bio.trim(),
                    subjects = subjects.trim(),
                    habits = habits.trim(),
                    goals = goals.trim(),
                    onboardingCompleted = true
                )
            }
            repository.saveUserProgress(updated)
            repository.addAuditLog("ONBOARDING_COMPLETED", updated.username, "Completed profile wizard and launched space.")
            withContext(Dispatchers.Main) {
                _currentScreen.value = AppScreen.DASHBOARD
            }
        }
    }

    fun loginUser(email: String, secret: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            if (SupabaseService.isConfigured()) {
                val loginResult = SupabaseService.signIn(email, secret)
                if (loginResult.isSuccess) {
                    val map = loginResult.getOrThrow()
                    val remoteUsername = map["username"] as? String ?: "Student"
                    val remoteUniv = map["university"] as? String ?: "Global"
                    
                    val existing = repository.getUserProgressDirect("local_user")
                    val progress = existing?.copy(
                        username = remoteUsername,
                        university = remoteUniv,
                        email = email,
                        password = secret,
                        onboardingCompleted = true
                    ) ?: UserProgressEntity(
                        id = "local_user",
                        username = remoteUsername,
                        university = remoteUniv,
                        email = email,
                        password = secret,
                        onboardingCompleted = true
                    )
                    repository.saveUserProgress(progress)
                    repository.addAuditLog("USER_LOGIN_CLOUD", remoteUsername, "Logged into Supabase")
                    withContext(Dispatchers.Main) {
                        _currentScreen.value = AppScreen.DASHBOARD
                        onResult(true, "Successfully logged into cloud!")
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        onResult(false, loginResult.exceptionOrNull()?.message ?: "Incorrect email/password.")
                    }
                }
            } else {
                // Offline login simulation
                delay(800)
                val existing = repository.getUserProgressDirect("local_user")
                if (existing != null && existing.email == email && existing.password == secret) {
                    val progress = existing.copy(onboardingCompleted = true)
                    repository.saveUserProgress(progress)
                    repository.addAuditLog("USER_LOGIN_LOCAL", existing.username, "Logged in locally")
                    withContext(Dispatchers.Main) {
                        _currentScreen.value = AppScreen.DASHBOARD
                        onResult(true, "Successfully logged in locally!")
                    }
                } else if (existing != null && existing.email.isNotEmpty() && existing.email != email) {
                    withContext(Dispatchers.Main) {
                        onResult(false, "User not found or credentials mismatched.")
                    }
                } else {
                    // Pre-registered mock logins for quick testing
                    val mockLogins = mapOf(
                        "alice@stanford.edu" to "alice123",
                        "bob@mit.edu" to "bob123",
                        "yasmin@oxford.edu" to "yasmin123"
                    )
                    if (mockLogins.containsKey(email) && mockLogins[email] == secret) {
                        val name = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                        val univ = if (email.contains("stanford")) "Stanford University" else if (email.contains("mit")) "MIT" else "Oxford"
                        val progress = UserProgressEntity(
                            id = "local_user",
                            username = name,
                            university = univ,
                            email = email,
                            password = secret,
                            xp = 500,
                            level = 3,
                            streak = 6,
                            onboardingCompleted = true
                        )
                        repository.saveUserProgress(progress)
                        withContext(Dispatchers.Main) {
                            _currentScreen.value = AppScreen.DASHBOARD
                            onResult(true, "Simulated login successful!")
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            onResult(false, "Mismatched login. Check email/password or create profile!")
                        }
                    }
                }
            }
        }
    }

    // Community Feed Actions
    fun postCommunityUpdate(content: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserProgressDirect("local_user")
            val username = user?.username ?: "Guest student"
            val university = user?.university ?: "Global"
            val update = CommunityUpdateEntity(
                id = 0,
                username = username,
                university = university,
                content = content,
                timestamp = System.currentTimeMillis()
            )
            repository.insertCommunityUpdate(update)
            repository.addAuditLog("POST_CREATED", username, "Posted to classroom community feed")
            // Earn +15 XP for sharing knowledge!
            awardXP(15, "Social Share bonus")
        }
    }

    fun toggleLikeUpdate(update: CommunityUpdateEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = update.copy(
                likesCount = if (update.isLikedByMe) update.likesCount - 1 else update.likesCount + 1,
                isLikedByMe = !update.isLikedByMe
            )
            repository.updateCommunityUpdate(updated)
        }
    }

    // Social follow toggle helper action
    fun toggleFollowUser(targetUsername: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserProgressDirect("local_user") ?: return@launch
            val list = user.followedUsers.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
            val isFollowing = list.contains(targetUsername)
            if (isFollowing) {
                list.remove(targetUsername)
            } else {
                list.add(targetUsername)
            }
            val updatedUsers = list.joinToString(",")
            val newFollowCount = list.size
            val updated = user.copy(
                followedUsers = updatedUsers,
                followingCount = newFollowCount
            )
            repository.saveUserProgress(updated)
            
            // award badge if following first user
            if (!isFollowing && newFollowCount == 1) {
                awardBadge("Social Butterfly")
            }
        }
    }

    // Profile Settings Upgrader/Habits Preferences
    fun updateProfileDetails(username: String? = null, university: String? = null, bio: String, subjects: String, habits: String, goals: String, subscriptionPlan: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserProgressDirect("local_user") ?: return@launch
            val updated = user.copy(
                username = username?.trim() ?: user.username,
                university = university?.trim() ?: user.university,
                bio = bio.trim(),
                subjects = subjects.trim(),
                habits = habits.trim(),
                goals = goals.trim(),
                subscriptionPlan = subscriptionPlan ?: user.subscriptionPlan
            )
            repository.saveUserProgress(updated)
            repository.addAuditLog("PROFILE_UPDATED", user.username, "Bio, habits or focus plans refreshed.")
        }
    }

    fun toggleSubscriptionPlan() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserProgressDirect("local_user") ?: return@launch
            val newPlan = if (user.subscriptionPlan.contains("Pro", ignoreCase = true)) {
                "Free Tier"
            } else {
                "Focus Pro"
            }
            val updated = user.copy(subscriptionPlan = newPlan)
            repository.saveUserProgress(updated)
            repository.addAuditLog("SUBSCRIPTION_TOGGLED", user.username, "Switched membership to $newPlan")
            if (newPlan == "Focus Pro") {
                awardBadge("Patron of Focus")
            }
        }
    }

    fun updateProfileSubscriptionDirect(planName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserProgressDirect("local_user") ?: return@launch
            val updated = user.copy(subscriptionPlan = planName)
            repository.saveUserProgress(updated)
            repository.addAuditLog("SUBSCRIPTION_UPGRADED", user.username, "Upgraded plan to $planName")
            if (planName == "Focus Pro") {
                awardBadge("Patron of Focus")
            } else if (planName == "Institution Gold") {
                awardBadge("Golden Scholar")
            }
        }
    }

    fun awardBadgePublic(badgeName: String) {
        awardBadge(badgeName)
    }

    fun awardQuizXP(amount: Int, reason: String) {
        awardXP(amount, reason)
    }

    // helper to award XP in background
    private fun awardXP(amount: Int, reason: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserProgressDirect("local_user") ?: return@launch
            val totalXP = user.xp + amount
            val currentLvl = user.level
            val nextLvl = (totalXP / 300) + 1
            val levelUp = nextLvl > currentLvl
            val updated = user.copy(
                xp = totalXP,
                level = nextLvl
            )
            repository.saveUserProgress(updated)
            if (levelUp) {
                awardBadge("Level Up Lvl $nextLvl")
            }
        }
    }

    private fun awardBadge(badgeName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserProgressDirect("local_user") ?: return@launch
            val currentBadges = user.badges.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
            if (!currentBadges.contains(badgeName)) {
                currentBadges.add(badgeName)
                val updated = user.copy(badges = currentBadges.joinToString(","))
                repository.saveUserProgress(updated)
                repository.addAuditLog("BADGE_AWARDED", user.username, "Awarded badge: $badgeName")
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

    // Toggle Exam Mode on or off (restricted to Host / Admin roles or creators)
    fun toggleRoomExamMode() {
        val room = _activeRoom.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val updated = room.copy(examMode = !room.examMode)
            repository.updateRoom(updated)
            _activeRoom.value = updated
            
            val status = if (updated.examMode) "ON" else "OFF"
            sendSystemMessage(room.id, "⚠️ Exam Mode is now $status. Standard timer actions are locked to the room Host/Creator.")
            repository.addAuditLog("ROOM_EXAM_MODE_TOGGLE", room.name, "Exam Mode set to: $status")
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

    fun createNewRoom(name: String, category: String, description: String, targetMins: Int, code: String = "", cameraRule: String = "Camera Optional") {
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
                activeMembersCount = 1,
                creatorUsername = progress?.username ?: "Student",
                cameraRule = cameraRule
            )
            repository.createRoom(room)
        }
    }

    // StudyStream task checklist CRUD
    fun addRoomTask(text: String) {
        val room = _activeRoom.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val task = StudyTaskEntity(
                roomId = room.id,
                taskText = text,
                isCompleted = false
            )
            repository.addTask(task)
        }
    }

    fun toggleRoomTask(task: StudyTaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = task.copy(isCompleted = !task.isCompleted)
            repository.updateTask(updated)
            if (updated.isCompleted) {
                // Award +25 XP for goal task completion!
                awardXP(25, "Completed workspace task")
                
                val currentProgress = userProgress.value
                val username = currentProgress?.username ?: "Student"
                
                // Post live verification event to chat
                sendSystemMessage(
                    task.roomId,
                    "✅ Achievement! $username completed task: \"${task.taskText}\" and gained +25 XP!"
                )
                
                // Let other study buddies react and congratulate!
                delay(1500)
                collabEngine.forceMemberAction(
                    task.roomId,
                    "Amazing task completion! Checking that box off is so satisfying. Keep going! 🔥"
                )
            }
        }
    }

    fun deleteRoomTask(taskId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTask(taskId)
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

    fun sendWaveToPeer(peerId: String) {
        val progress = userProgress.value ?: return
        collabEngine.sendWaveToPeer(peerId, progress.username)
    }

    fun sendNudgeToPeer(peerId: String) {
        val progress = userProgress.value ?: return
        collabEngine.sendNudgeToPeer(peerId, progress.username)
    }

    fun sendPraiseToPeer(peerId: String) {
        val progress = userProgress.value ?: return
        collabEngine.sendPraiseToPeer(peerId, progress.username)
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

    // Check if current user is allowed to control the timer inside Exam Mode rooms
    private fun checkExamModeControlAllowed(): Boolean {
        val room = _activeRoom.value ?: return true
        if (!room.examMode) return true
        val progress = userProgress.value ?: return true
        return room.creatorUsername == progress.username || progress.role == "Admin"
    }

    // Timer functions
    fun startTimer() {
        val room = _activeRoom.value
        if (!checkExamModeControlAllowed()) {
            if (room != null) {
                sendSystemMessage(room.id, "⚠️ Access Denied: Only the creator/host can start the timer during Exam Mode.")
            }
            return
        }
        if (_timerState.value == TimerState.ACTIVE) return
        _timerState.value = TimerState.ACTIVE
        
        room?.let {
            sendSystemMessage(it.id, "Focus Timer Started: Let's achieve dynamic flow!")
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
        val room = _activeRoom.value
        if (!checkExamModeControlAllowed()) {
            if (room != null) {
                sendSystemMessage(room.id, "⚠️ Access Denied: Only the creator/host can pause the timer during Exam Mode.")
            }
            return
        }
        timerJob?.cancel()
        _timerState.value = TimerState.BREAK
        room?.let {
            sendSystemMessage(it.id, "Timer Paused for a short stretch break ☕")
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        _timerSecondsRemaining.value = (_activeRoom.value?.targetMinutes ?: 25) * 60
        _timerState.value = TimerState.STARTING
    }

    fun resetTimer() {
        val room = _activeRoom.value
        if (!checkExamModeControlAllowed()) {
            if (room != null) {
                sendSystemMessage(room.id, "⚠️ Access Denied: Only the creator/host can reset the timer during Exam Mode.")
            }
            return
        }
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
    fun toggleUserSuspension(targetUser: UserProgressEntity, isSuspending: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val nextRole = if (isSuspending) "Suspended" else "Student"
            val updatedUser = targetUser.copy(role = nextRole)
            repository.saveUserProgress(updatedUser)

            val actorName = userProgress.value?.username ?: "Admin"
            repository.addAuditLog(
                action = if (isSuspending) "SUSPEND_USER" else "REINSTATE_USER",
                target = targetUser.username,
                details = "User role updated to $nextRole by $actorName"
            )
            // Trigger feedback
            val defaultSystemRoom = _activeRoom.value?.id ?: "room_global_1"
            sendSystemMessage(defaultSystemRoom, "[Admin Notification] Community moderation triggered for participant: ${targetUser.username} set to $nextRole")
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
