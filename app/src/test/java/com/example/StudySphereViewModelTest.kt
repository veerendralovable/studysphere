package com.example

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.example.ui.AppScreen
import com.example.ui.StudySphereViewModel
import com.example.ui.TimerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudySphereViewModelTest {

    private lateinit var context: Application
    private lateinit var viewModel: StudySphereViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    private var allRoomsJob: Job? = null
    private var userProgressJob: Job? = null
    private var roomTasksJob: Job? = null

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        
        // Force offline mode to bypass Supabase network requests in unit tests
        com.example.services.SupabaseService.forceOffline = true

        // Clean slate: reset existing DB instance and delete the DB file from disk
        com.example.data.StudySphereDatabase.resetDatabase()
        context.deleteDatabase("studysphere_database")

        viewModel = StudySphereViewModel(context)
        
        // Active collection jobs to trigger 'WhileSubscribed' Flow loading
        allRoomsJob = viewModel.allRooms.onEach {}.launchIn(viewModel.viewModelScope)
        userProgressJob = viewModel.userProgress.onEach {}.launchIn(viewModel.viewModelScope)
        roomTasksJob = viewModel.roomTasks.onEach {}.launchIn(viewModel.viewModelScope)
        
        // Wait for background DB default room seeding to finish
        waitAndIdle({ viewModel.allRooms.value.isNotEmpty() }, maxSeconds = 5)
    }

    @After
    fun tearDown() {
        allRoomsJob?.cancel()
        userProgressJob?.cancel()
        roomTasksJob?.cancel()
        com.example.data.StudySphereDatabase.resetDatabase()
        Dispatchers.resetMain()
    }

    /**
     * Helper to safely wait for a condition while yielding CPU time to background
     * database writers (via real sleep) and processing the Robolectric Main Looper.
     */
    private fun waitAndIdle(condition: () -> Boolean, maxSeconds: Int = 5) {
        var attempts = 0
        val maxAttempts = maxSeconds * 10
        while (!condition() && attempts < maxAttempts) {
            shadowOf(Looper.getMainLooper()).idle()
            testDispatcher.scheduler.advanceTimeBy(100)
            Thread.sleep(100)
            attempts++
        }
    }

    @Test
    fun testInitialState() {
        // App starts in Onboarding screen by default
        assertEquals(AppScreen.ONBOARDING, viewModel.currentScreen.value)
        assertEquals("None", viewModel.ambienceTrack.value)
        assertFalse(viewModel.isAmbiencePlaying.value)
        assertEquals(TimerState.STARTING, viewModel.timerState.value)
    }

    @Test
    fun testRegisterUser_Success_Simulation() {
        var callbackSuccess = false
        var message = ""

        viewModel.registerUser(
            email = "user_test_unique@stanford.edu",
            name = "Test Scholar",
            university = "Stanford University",
            secret = "password123"
        ) { success, msg ->
            callbackSuccess = success
            message = msg
        }

        // Wait for simulation background operations to finish
        waitAndIdle({ callbackSuccess }, maxSeconds = 6)

        val progress = viewModel.userProgress.value
        println("[DIAGNOSTIC] testRegisterUser_Success_Simulation:")
        println("  callbackSuccess : $callbackSuccess")
        println("  message         : $message")
        println("  username        : ${progress?.username}")
        println("  university      : ${progress?.university}")
        println("  email           : ${progress?.email}")

        assertTrue("Callback should be invoked upon registration", callbackSuccess)
        assertTrue(message.contains("successful") || message.contains("cloud") || message.contains("successfully"))
        assertEquals(AppScreen.DASHBOARD, viewModel.currentScreen.value)

        assertNotNull(progress)
        assertEquals("Test Scholar", progress?.username)
        assertEquals("Stanford University", progress?.university)
        assertEquals("user_test_unique@stanford.edu", progress?.email)
    }

    @Test
    fun testMockLoginUser_Alice() {
        var callbackSuccess = false
        var message = ""

        viewModel.loginUser(
            email = "alice@stanford.edu",
            secret = "alice123"
        ) { success, msg ->
            callbackSuccess = success
            message = msg
        }

        // Wait for simulation background operations to finish
        waitAndIdle({ callbackSuccess }, maxSeconds = 6)

        val progress = viewModel.userProgress.value
        println("[DIAGNOSTIC] testMockLoginUser_Alice:")
        println("  callbackSuccess : $callbackSuccess")
        println("  message         : $message")
        println("  username        : ${progress?.username}")

        assertTrue("Callback should be invoked upon login success", callbackSuccess)
        assertEquals(AppScreen.DASHBOARD, viewModel.currentScreen.value)

        assertNotNull(progress)
        assertEquals("Alice", progress?.username)
    }

    @Test
    fun testMockLoginUser_WrongCredentials() {
        var callbackCalled = false
        var callbackSuccess = true

        viewModel.loginUser(
            email = "alice@stanford.edu",
            secret = "wrong_password"
        ) { success, msg ->
            callbackSuccess = success
            callbackCalled = true
        }

        // Wait for login processing to complete
        waitAndIdle({ callbackCalled }, maxSeconds = 6)

        val progress = viewModel.userProgress.value
        println("[DIAGNOSTIC] testMockLoginUser_WrongCredentials:")
        println("  callbackCalled  : $callbackCalled")
        println("  callbackSuccess : $callbackSuccess")
        println("  username        : ${progress?.username}")

        assertTrue("Wrong credentials should trigger completion callback", callbackCalled)
        assertFalse(callbackSuccess)
        assertFalse(viewModel.currentScreen.value == AppScreen.DASHBOARD)
    }

    @Test
    fun testSearchRooms() {
        val listAll = viewModel.allRooms.value
        assertTrue("Expected seeded rooms to exist", listAll.isNotEmpty())

        val listUniv = viewModel.searchRooms("University")
        assertTrue("Expected university room containing 'University'", listUniv.any { it.name.contains("University") })

        val listNonexistent = viewModel.searchRooms("RandomXyzRoomNonexistent")
        assertTrue(listNonexistent.isEmpty())
    }

    @Test
    fun testJoinAndLeaveStudyRoom() {
        val rooms = viewModel.allRooms.value
        assertTrue(rooms.isNotEmpty())
        val roomToJoin = rooms.first()

        viewModel.joinRoom(roomToJoin)

        assertEquals(AppScreen.STUDY_ROOM, viewModel.currentScreen.value)
        assertEquals(roomToJoin.id, viewModel.activeRoom.value?.id)
        assertEquals(TimerState.STARTING, viewModel.timerState.value)

        // Leave room
        viewModel.navigateTo(AppScreen.DASHBOARD)
        assertNull(viewModel.activeRoom.value)
    }

    @Test
    fun testTimerControls() {
        val rooms = viewModel.allRooms.value
        val roomToJoin = rooms.first()
        viewModel.joinRoom(roomToJoin)

        // Start timer
        viewModel.startTimer()
        assertEquals(TimerState.ACTIVE, viewModel.timerState.value)

        // Pause timer
        viewModel.pauseTimer()
        assertEquals(TimerState.BREAK, viewModel.timerState.value)

        // Reset timer
        viewModel.resetTimer()
        assertEquals(TimerState.STARTING, viewModel.timerState.value)
    }

    @Test
    fun testAmbienceSoundOptions() {
        viewModel.setAmbience("Rain Storm")
        assertEquals("Rain Storm", viewModel.ambienceTrack.value)
        assertTrue(viewModel.isAmbiencePlaying.value)

        // Toggle playback
        viewModel.toggleAmbiencePlayback()
        assertFalse(viewModel.isAmbiencePlaying.value)

        viewModel.toggleAmbiencePlayback()
        assertTrue(viewModel.isAmbiencePlaying.value)
    }

    @Test
    fun testAddRoomTaskAndToggle() {
        val rooms = viewModel.allRooms.value
        val roomToJoin = rooms.first()
        viewModel.joinRoom(roomToJoin)

        viewModel.addRoomTask("Prepare study guidelines")

        // Wait until task is registered in roomTasks Flow
        waitAndIdle({ viewModel.roomTasks.value.any { it.taskText == "Prepare study guidelines" } }, maxSeconds = 5)

        val tasks = viewModel.roomTasks.value
        assertTrue(tasks.any { it.taskText == "Prepare study guidelines" })

        val taskToToggle = tasks.first { it.taskText == "Prepare study guidelines" }
        assertFalse(taskToToggle.isCompleted)

        viewModel.toggleRoomTask(taskToToggle)

        // Wait for task toggle status to propagate back
        waitAndIdle({ viewModel.roomTasks.value.first { it.taskText == "Prepare study guidelines" }.isCompleted }, maxSeconds = 5)

        val updatedTask = viewModel.roomTasks.value.first { it.taskText == "Prepare study guidelines" }
        assertTrue(updatedTask.isCompleted)
    }

    @Test
    fun testCustomFocusGoalUpdate() {
        val customGoal = "Finish CS assignment on dynamic programming"
        viewModel.updateGoal(customGoal)
        assertEquals(customGoal, viewModel.customFocusGoal.value)
    }
}
