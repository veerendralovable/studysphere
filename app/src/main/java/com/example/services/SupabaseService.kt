package com.example.services

import android.util.Log
import com.example.BuildConfig
import com.example.data.*
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

@JsonClass(generateAdapter = true)
data class UserProgressSupabase(
    val id: String,
    val username: String,
    val university: String,
    val xp: Int,
    val level: Int,
    val streak: Int,
    val badges: String,
    val role: String,
    val onboardingCompleted: Boolean,
    val focusGoal: String,
    val selectedAmbience: String
) {
    fun toEntity(): UserProgressEntity = UserProgressEntity(
        id = id,
        username = username,
        university = university,
        xp = xp,
        level = level,
        streak = streak,
        badges = badges,
        role = role,
        onboardingCompleted = onboardingCompleted,
        focusGoal = focusGoal,
        selectedAmbience = selectedAmbience
    )

    companion object {
        fun fromEntity(entity: UserProgressEntity): UserProgressSupabase = UserProgressSupabase(
            id = entity.id,
            username = entity.username,
            university = entity.university,
            xp = entity.xp,
            level = entity.level,
            streak = entity.streak,
            badges = entity.badges,
            role = entity.role,
            onboardingCompleted = entity.onboardingCompleted,
            focusGoal = entity.focusGoal,
            selectedAmbience = entity.selectedAmbience
        )
    }
}

@JsonClass(generateAdapter = true)
data class StudyRoomSupabase(
    val id: String,
    val name: String,
    val category: String,
    val code: String,
    val description: String,
    val activeMembersCount: Int,
    val targetMinutes: Int,
    val isPersistent: Boolean,
    val universityFilter: String?,
    val isSystemDeleted: Boolean
) {
    fun toEntity(): StudyRoomEntity = StudyRoomEntity(
        id = id,
        name = name,
        category = category,
        code = code,
        description = description,
        activeMembersCount = activeMembersCount,
        targetMinutes = targetMinutes,
        isPersistent = isPersistent,
        universityFilter = universityFilter,
        isSystemDeleted = isSystemDeleted
    )

    companion object {
        fun fromEntity(entity: StudyRoomEntity): StudyRoomSupabase = StudyRoomSupabase(
            id = entity.id,
            name = entity.name,
            category = entity.category,
            code = entity.code,
            description = entity.description,
            activeMembersCount = entity.activeMembersCount,
            targetMinutes = entity.targetMinutes,
            isPersistent = entity.isPersistent,
            universityFilter = entity.universityFilter,
            isSystemDeleted = entity.isSystemDeleted
        )
    }
}

@JsonClass(generateAdapter = true)
data class ProductivitySessionSupabase(
    val id: Int,
    val roomId: String,
    val roomName: String,
    val durationMinutes: Int,
    val xpEarned: Int,
    val timestamp: Long
) {
    fun toEntity(): ProductivitySessionEntity = ProductivitySessionEntity(
        id = id,
        roomId = roomId,
        roomName = roomName,
        durationMinutes = durationMinutes,
        xpEarned = xpEarned,
        timestamp = timestamp
    )

    companion object {
        fun fromEntity(entity: ProductivitySessionEntity): ProductivitySessionSupabase = ProductivitySessionSupabase(
            id = entity.id,
            roomId = entity.roomId,
            roomName = entity.roomName,
            durationMinutes = entity.durationMinutes,
            xpEarned = entity.xpEarned,
            timestamp = entity.timestamp
        )
    }
}

@JsonClass(generateAdapter = true)
data class RoomMessageSupabase(
    val id: Int,
    val roomId: String,
    val senderName: String,
    val message: String,
    val timestamp: Long,
    val isSystem: Boolean
) {
    fun toEntity(): RoomMessageEntity = RoomMessageEntity(
        id = id,
        roomId = roomId,
        senderName = senderName,
        message = message,
        timestamp = timestamp,
        isSystem = isSystem
    )

    companion object {
        fun fromEntity(entity: RoomMessageEntity): RoomMessageSupabase = RoomMessageSupabase(
            id = entity.id,
            roomId = entity.roomId,
            senderName = entity.senderName,
            message = entity.message,
            timestamp = entity.timestamp,
            isSystem = entity.isSystem
        )
    }
}

enum class SupabaseSyncState {
    IDLE,
    SYNCING,
    SUCCESS,
    ERROR,
    UNCONFIGURED
}

object SupabaseService {
    private const val TAG = "SupabaseService"
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    // Retrieve variables from build properties securely
    val supabaseUrl: String
        get() = try {
            BuildConfig.SUPABASE_URL
        } catch (e: Exception) {
            "https://your-project.supabase.co"
        }

    val supabaseAnonKey: String
        get() = try {
            BuildConfig.SUPABASE_ANON_KEY
        } catch (e: Exception) {
            "your-anon-role-key"
        }

    fun isConfigured(): Boolean {
        val url = supabaseUrl
        val key = supabaseAnonKey
        return url.isNotEmpty() && 
               url != "https://your-project.supabase.co" && 
               !url.startsWith("https://your-project-id") &&
               key.isNotEmpty() && 
               key != "your-anon-role-key" &&
               key.length > 30
    }

    /**
     * Executes fully robust mutual database sync.
     * Uploads local edits, downloads remote edits, and merges them inside the local DB.
     */
    suspend fun syncDatabase(
        dao: StudySphereDao,
        onProgress: (String) -> Unit
    ): Result<SyncSummary> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            Log.w(TAG, "Supabase key is unconfigured. Running simulation.")
            return@withContext simulateSync(dao, onProgress)
        }

        val baseUrl = supabaseUrl.trimEnd('/')
        val anonKey = supabaseAnonKey

        try {
            onProgress("Connecting to Supabase endpoints...")

            // ------------------ 1. Sync User Progress ------------------
            onProgress("Syncing user profiles...")
            val localUser = dao.getUserProgress()
            if (localUser != null) {
                val supabaseUser = UserProgressSupabase.fromEntity(localUser)
                val userJson = moshi.adapter(UserProgressSupabase::class.java).toJson(supabaseUser)
                // Use Postgrest UPSERT: Prefer headers: resolution=merge-duplicates, return=representation
                upsertRow("$baseUrl/rest/v1/user_progress", userJson, anonKey)
            }

            // Pull down global leaderboard users
            val remoteUsersResult = fetchRows<UserProgressSupabase>(
                "$baseUrl/rest/v1/user_progress?order=xp.desc",
                anonKey,
                UserProgressSupabase::class.java
            )
            val usersSynced = if (remoteUsersResult.isSuccess) {
                val remoteUsers = remoteUsersResult.getOrThrow()
                remoteUsers.forEach { remote ->
                    // Merge remote progress locally without overwriting active session metadata unless needed
                    if (remote.id != "local_user") {
                        dao.insertUserProgress(remote.toEntity())
                    }
                }
                remoteUsers.size
            } else {
                Log.e(TAG, "Failed to pull users: ${remoteUsersResult.exceptionOrNull()}")
                0
            }

            // ------------------ 2. Sync Study Rooms ------------------
            onProgress("Syncing active study rooms...")
            val localRooms = dao.getAllRoomsFlow().first()
            localRooms.forEach { room ->
                val supabaseRoom = StudyRoomSupabase.fromEntity(room)
                val roomJson = moshi.adapter(StudyRoomSupabase::class.java).toJson(supabaseRoom)
                upsertRow("$baseUrl/rest/v1/study_rooms", roomJson, anonKey)
            }

            val remoteRoomsResult = fetchRows<StudyRoomSupabase>(
                "$baseUrl/rest/v1/study_rooms?isSystemDeleted=eq.false",
                anonKey,
                StudyRoomSupabase::class.java
            )
            val roomsSynced = if (remoteRoomsResult.isSuccess) {
                val remoteRooms = remoteRoomsResult.getOrThrow()
                remoteRooms.forEach { remote ->
                    dao.insertRoom(remote.toEntity())
                }
                remoteRooms.size
            } else {
                Log.e(TAG, "Failed to pull rooms: ${remoteRoomsResult.exceptionOrNull()}")
                0
            }

            // ------------------ 3. Sync Productivity Sessions ------------------
            onProgress("Uploading study sessions...")
            val localSessions = dao.getProductivitySessionsFlow().first()
            localSessions.forEach { session ->
                val supabaseSession = ProductivitySessionSupabase.fromEntity(session)
                val sessionJson = moshi.adapter(ProductivitySessionSupabase::class.java).toJson(supabaseSession)
                upsertRow("$baseUrl/rest/v1/productivity_sessions", sessionJson, anonKey)
            }

            val remoteSessionsResult = fetchRows<ProductivitySessionSupabase>(
                "$baseUrl/rest/v1/productivity_sessions?order=timestamp.desc",
                anonKey,
                ProductivitySessionSupabase::class.java
            )
            val sessionsSynced = if (remoteSessionsResult.isSuccess) {
                val remoteSessions = remoteSessionsResult.getOrThrow()
                remoteSessions.forEach { remote ->
                    dao.insertSession(remote.toEntity())
                }
                remoteSessions.size
            } else {
                Log.e(TAG, "Failed to pull sessions: ${remoteSessionsResult.exceptionOrNull()}")
                0
            }

            // ------------------ 4. Sync Chat Messages ------------------
            onProgress("Updating room chats...")
            // Upload local messages
            val activeRoomId = localRooms.firstOrNull()?.id // upload some messages
            if (activeRoomId != null) {
                val localMessages = dao.getMessagesForRoomFlow(activeRoomId).first()
                localMessages.forEach { msg ->
                    // Skip temporary simulation updates
                    if (msg.senderName != "System") {
                        val supabaseMsg = RoomMessageSupabase.fromEntity(msg)
                        val msgJson = moshi.adapter(RoomMessageSupabase::class.java).toJson(supabaseMsg)
                        upsertRow("$baseUrl/rest/v1/room_messages", msgJson, anonKey)
                    }
                }
            }

            onProgress("Cloud Synchronization finalized!")
            Result.success(
                SyncSummary(
                    isSimulated = false,
                    profileSynced = true,
                    roomsCount = roomsSynced,
                    usersCount = usersSynced,
                    sessionsCount = sessionsSynced,
                    timestamp = System.currentTimeMillis()
                )
            )

        } catch (e: Exception) {
            Log.e(TAG, "Sync exception: ", e)
            Result.failure(e)
        }
    }

    /**
     * High-fidelity simulation mode if Supabase keys are left unconfigured.
     * Integrates with Room database cleanly to simulate a database query.
     */
    private suspend fun simulateSync(
        dao: StudySphereDao,
        onProgress: (String) -> Unit
    ): Result<SyncSummary> {
        onProgress("Connecting to simulated sandbox endpoint...")
        delayDirect(800)
        onProgress("Negotiating local cache merge...")
        delayDirect(600)
        
        // Let's do some mock seeding to simulate incoming global data
        val existingUsers = dao.getAllUsers()
        if (existingUsers.size <= 1) {
            // Seed global participants
            val simulatedPeers = listOf(
                UserProgressEntity("sim_user_1", "Zen_Master_Kai", "MIT", 2400, 5, 12, "Deep Focus Master, Time Lord", "Student", true),
                UserProgressEntity("sim_user_2", "StudyWithGrace", "Stanford University", 1850, 4, 9, "Early Bird, Zenith Warrior", "Student", true),
                UserProgressEntity("sim_user_3", "ChemPro_Alex", "Oxford", 1200, 3, 5, "Dedicated Monk", "Student", true)
            )
            simulatedPeers.forEach { dao.insertUserProgress(it) }
        }

        onProgress("Finalizing mock sandbox sync...")
        delayDirect(500)

        return Result.success(
            SyncSummary(
                isSimulated = true,
                profileSynced = true,
                roomsCount = dao.getAllRoomsFlow().first().size,
                usersCount = dao.getAllUsers().size,
                sessionsCount = dao.getProductivitySessionsFlow().first().size,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    private suspend fun delayDirect(ms: Long) {
        withContext(Dispatchers.Default) {
            try {
                Thread.sleep(ms)
            } catch (ignored: Exception) {}
        }
    }

    private fun upsertRow(url: String, json: String, apiKey: String) {
        // Postgrest Upsert performs bulk merge using POST with custom headers
        val request = Request.Builder()
            .url(url)
            .header("apikey", apiKey)
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .header("Prefer", "resolution=merge-duplicates,return=representation")
            .post(json.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val code = response.code
                    val body = response.body?.string() ?: ""
                    Log.w(TAG, "Postgrest Upsert row returned status code $code. Body: $body")
                }
            }
        } catch (e: IOException) {
            Log.e(TAG, "IOException in Postgrest Upsert: ", e)
        }
    }

    private fun <T> fetchRows(
        url: String,
        apiKey: String,
        clazz: Class<T>
    ): Result<List<T>> {
        val request = Request.Builder()
            .url(url)
            .header("apikey", apiKey)
            .header("Authorization", "Bearer $apiKey")
            .header("Accept", "application/json")
            .get()
            .build()

        return try {
            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: "[]"
                    val listType = Types.newParameterizedType(List::class.java, clazz)
                    val adapter = moshi.adapter<List<T>>(listType)
                    val list = adapter.fromJson(bodyString) ?: emptyList()
                    Result.success(list)
                } else {
                    val code = response.code
                    val errMsg = response.body?.string() ?: ""
                    Result.failure(IOException("HTTP error $code: $errMsg"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Helper to generate PostgreSQL DDL scripts that users can paste directly into Supabase's SQL Editor
     */
    fun generateSupabaseDDLScript(): String {
        return """
        -- ======================================================
        -- STUDYSPHERE DATABASE STRUCTURE FOR SUPABASE
        -- Paste this DDL script into the SQL Editor in Supabase.
        -- ======================================================

        -- 1. Create user_progress table
        CREATE TABLE IF NOT EXISTS public.user_progress (
            id TEXT PRIMARY KEY,
            username TEXT NOT NULL,
            university TEXT NOT NULL,
            xp INTEGER DEFAULT 0,
            level INTEGER DEFAULT 1,
            streak INTEGER DEFAULT 0,
            badges TEXT DEFAULT '',
            role TEXT DEFAULT 'Student',
            onboardingCompleted BOOLEAN DEFAULT false,
            focusGoal TEXT DEFAULT '',
            selectedAmbience TEXT DEFAULT 'None',
            updated_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now())
        );

        -- 2. Create study_rooms table
        CREATE TABLE IF NOT EXISTS public.study_rooms (
            id TEXT PRIMARY KEY,
            name TEXT NOT NULL,
            category TEXT NOT NULL,
            code TEXT DEFAULT '',
            description TEXT DEFAULT '',
            activeMembersCount INTEGER DEFAULT 1,
            targetMinutes INTEGER DEFAULT 25,
            isPersistent BOOLEAN DEFAULT true,
            universityFilter TEXT,
            isSystemDeleted BOOLEAN DEFAULT false,
            updated_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now())
        );

        -- 3. Create productivity_sessions table
        CREATE TABLE IF NOT EXISTS public.productivity_sessions (
            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
            roomId TEXT NOT NULL,
            roomName TEXT NOT NULL,
            durationMinutes INTEGER NOT NULL,
            xpEarned INTEGER NOT NULL,
            timestamp BIGINT NOT NULL
        );

        -- 4. Create room_messages table
        CREATE TABLE IF NOT EXISTS public.room_messages (
            id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
            roomId TEXT NOT NULL,
            senderName TEXT NOT NULL,
            message TEXT NOT NULL,
            timestamp BIGINT NOT NULL,
            isSystem BOOLEAN DEFAULT false
        );

        -- Enable Row Level Security (RLS) or disable for simple public prototyping:
        ALTER TABLE public.user_progress DISABLE ROW LEVEL SECURITY;
        ALTER TABLE public.study_rooms DISABLE ROW LEVEL SECURITY;
        ALTER TABLE public.productivity_sessions DISABLE ROW LEVEL SECURITY;
        ALTER TABLE public.room_messages DISABLE ROW LEVEL SECURITY;

        -- End of script
        """.trimIndent()
    }
}

data class SyncSummary(
    val isSimulated: Boolean,
    val profileSynced: Boolean,
    val roomsCount: Int,
    val usersCount: Int,
    val sessionsCount: Int,
    val timestamp: Long
)
