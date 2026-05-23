package com.example.collab

import com.example.data.RoomMessageEntity
import com.example.data.UserProgressEntity
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random

data class CollabMember(
    val name: String,
    val university: String,
    val isOnline: Boolean,
    val actionState: String, // "Focusing 🗲", "Cozy break ☕", "Idle", "Joined"
    val level: Int,
    val streak: Int,
    val xp: Int
)

class LiveCollabEngine(
    private val onNewMessage: (RoomMessageEntity) -> Unit,
    private val onParticipantCountChanged: (String, Int) -> Unit
) {
    private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var simulationJob: Job? = null

    private val _members = MutableStateFlow<List<CollabMember>>(emptyList())
    val members: StateFlow<List<CollabMember>> = _members

    private val poolOfStudents = listOf(
        CollabMember("Kavya", "IIT Bombay", true, "Joined", 4, 12, 450),
        CollabMember("Emma", "Oxford", true, "Idle", 3, 5, 290),
        CollabMember("Sora", "Tokyo University", true, "Focusing 🗲", 6, 21, 980),
        CollabMember("Mateo", "Universidad de Buenos Aires", true, "Cozy break ☕", 2, 3, 150),
        CollabMember("Siddharth", "IISc Bangalore", true, "Focusing 🗲", 5, 15, 620),
        CollabMember("Ji-eun", "Seoul National", true, "Idle", 7, 30, 1400),
        CollabMember("William", "Cambridge", true, "Joined", 3, 8, 380),
        CollabMember("Chloe", "Sorbonne", true, "Focusing 🗲", 4, 10, 510)
    )

    private val simulatedComments = listOf(
        "Let's focus up guys, this exam won't study itself! 🚀",
        "Just finished my dynamic programming question, taking a 5 min break. ☕",
        "The Rain ambience is absolute gold, highly recommend!",
        "Struggling slightly with Quantum Mechanics today but StudySphere keeping me in the zone.",
        "Joined from the library! Happy focusing everyone. 📚",
        "Let's level up together! Hit that start button!",
        "Awesome streak Sora! Keep it rolling! ⭐",
        "Perfect time for Pomodoro, let's go!"
    )

    fun startSimulation(roomId: String) {
        stopSimulation()
        _members.value = poolOfStudents.shuffled().take(Random.nextInt(3, 6))
        onParticipantCountChanged(roomId, _members.value.size + 1) // +1 for the self user

        simulationJob = coroutineScope.launch {
            while (isActive) {
                delay(Random.nextLong(15000, 25000)) // message or action update every 15-25 seconds
                if (!isActive) break

                val currentList = _members.value.toMutableList()
                if (currentList.isEmpty()) continue

                val actionChoice = Random.nextInt(0, 4)
                val targetIndex = Random.nextInt(0, currentList.size)
                val targetUser = currentList[targetIndex]

                when (actionChoice) {
                    0 -> {
                        // User changes status
                        val states = listOf("Focusing 🗲", "Cozy break ☕", "Idle")
                        val newState = states.filter { it != targetUser.actionState }.random()
                        currentList[targetIndex] = targetUser.copy(actionState = newState)
                        _members.value = currentList

                        val activityMsg = RoomMessageEntity(
                            roomId = roomId,
                            senderName = "System",
                            message = "${targetUser.name} is now $newState",
                            isSystem = true
                        )
                        onNewMessage(activityMsg)
                    }
                    1 -> {
                        // User leaves
                        currentList.removeAt(targetIndex)
                        _members.value = currentList
                        onParticipantCountChanged(roomId, currentList.size + 1)

                        val leaveMsg = RoomMessageEntity(
                            roomId = roomId,
                            senderName = "System",
                            message = "${targetUser.name} left the study room",
                            isSystem = true
                        )
                        onNewMessage(leaveMsg)
                    }
                    2 -> {
                        // Someone new joins
                        val remainingPool = poolOfStudents.filter { member -> 
                            currentList.none { it.name == member.name } 
                        }
                        if (remainingPool.isNotEmpty()) {
                            val newcomer = remainingPool.random().copy(actionState = "Joined")
                            currentList.add(newcomer)
                            _members.value = currentList
                            onParticipantCountChanged(roomId, currentList.size + 1)

                            val joinMsg = RoomMessageEntity(
                                roomId = roomId,
                                senderName = "System",
                                message = "${newcomer.name} joined from ${newcomer.university}! 👋",
                                isSystem = true
                            )
                            onNewMessage(joinMsg)
                        }
                    }
                    3 -> {
                        // Message posted
                        val msgText = simulatedComments.random()
                        val chatMsg = RoomMessageEntity(
                            roomId = roomId,
                            senderName = targetUser.name,
                            message = msgText,
                            isSystem = false
                        )
                        onNewMessage(chatMsg)
                    }
                }
            }
        }
    }

    fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
    }

    fun forceMemberAction(roomId: String, actionText: String) {
        coroutineScope.launch {
            val membersList = _members.value
            if (membersList.isNotEmpty()) {
                val member = membersList.random()
                val chatMsg = RoomMessageEntity(
                    roomId = roomId,
                    senderName = member.name,
                    message = actionText,
                    isSystem = false
                )
                onNewMessage(chatMsg)
            }
        }
    }
}
