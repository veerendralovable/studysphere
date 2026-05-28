package com.example.collab

import com.example.data.RoomMessageEntity
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random

data class CollabMember(
    val id: String,
    val name: String,
    val university: String,
    val isOnline: Boolean,
    val actionState: String, // "Focusing 🗲", "Cozy break ☕", "Idle", "Joined"
    val level: Int,
    val streak: Int,
    val xp: Int,
    val currentTask: String = "Reviewing general notes",
    val avatarEmoji: String = "📚",
    val cameraOn: Boolean = true,
    val isHandRaised: Boolean = false,
    val isWaved: Boolean = false,
    val isNudged: Boolean = false,
    val gradientIndex: Int = 0
)

class LiveCollabEngine(
    private val onNewMessage: (RoomMessageEntity) -> Unit,
    private val onParticipantCountChanged: (String, Int) -> Unit
) {
    private val _members = MutableStateFlow<List<CollabMember>>(emptyList())
    val members: StateFlow<List<CollabMember>> = _members

    private var simulationScope: CoroutineScope? = null
    private var activeRoomId: String? = null

    // Predefined simulated peers with rich StudyStream profiles
    private val availablePeers = listOf(
        CollabMember(
            id = "peer_emily",
            name = "Emily Watson",
            university = "Oxford University",
            isOnline = true,
            actionState = "Focusing 🗲",
            level = 14,
            streak = 12,
            xp = 2400,
            currentTask = "Solving Organic Chemistry exercises 🧪",
            avatarEmoji = "👩‍🔬",
            cameraOn = true,
            gradientIndex = 0
        ),
        CollabMember(
            id = "peer_kaito",
            name = "Kaito Tanaka",
            university = "Kyoto University",
            isOnline = true,
            actionState = "Focusing 🗲",
            level = 22,
            streak = 45,
            xp = 6800,
            currentTask = "Refactoring Rust compiler components 💻",
            avatarEmoji = "🧑‍💻",
            cameraOn = true,
            gradientIndex = 1
        ),
        CollabMember(
            id = "peer_mateo",
            name = "Mateo Silva",
            university = "Univ of São Paulo",
            isOnline = true,
            actionState = "Cozy break ☕",
            level = 8,
            streak = 5,
            xp = 1200,
            currentTask = "Sketching architectural perspective layout 📐",
            avatarEmoji = "🎨",
            cameraOn = false,
            gradientIndex = 2
        ),
        CollabMember(
            id = "peer_aria",
            name = "Aria Vance",
            university = "Stanford University",
            isOnline = true,
            actionState = "Focusing 🗲",
            level = 18,
            streak = 19,
            xp = 4100,
            currentTask = "Analyzing neural net training parameters 🔬",
            avatarEmoji = "🧬",
            cameraOn = true,
            gradientIndex = 3
        ),
        CollabMember(
            id = "peer_zoe",
            name = "Zoe Dubois",
            university = "Sorbonne University",
            isOnline = true,
            actionState = "Focusing 🗲",
            level = 11,
            streak = 8,
            xp = 1900,
            currentTask = "Drafting 18th-century French philosophy paper ✍️",
            avatarEmoji = "📚",
            cameraOn = true,
            gradientIndex = 4
        )
    )

    fun startSimulation(roomId: String) {
        stopSimulation()
        activeRoomId = roomId

        // Start with 3 active co-studyers
        val initialPeers = availablePeers.shuffled().take(3).map { it.copy(isOnline = true) }
        _members.value = initialPeers

        // Notify room that peers have joined
        onParticipantCountChanged(roomId, initialPeers.size + 1) // +1 for the actual user

        simulationScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
        simulationScope?.launch {
            // Welcome log for other students inside the feed
            delay(1000)
            initialPeers.forEach { peer ->
                onNewMessage(
                    RoomMessageEntity(
                        roomId = roomId,
                        senderName = "System",
                        message = "👤 ${peer.name} (${peer.university}) joined the study room.",
                        isSystem = true
                    )
                )
                delay(800)
            }

            // Interactive simulation ticker
            while (isActive) {
                delay(25000) // Trigger an action every 25 seconds
                val currentList = _members.value.toMutableList()
                if (currentList.isEmpty()) continue

                val randomIndex = Random.nextInt(currentList.size)
                val targetPeer = currentList[randomIndex]

                // Random interaction event
                when (Random.nextInt(5)) {
                    0 -> {
                        // Toggle camera feed state
                        val newCam = !targetPeer.cameraOn
                        val updatedState = targetPeer.copy(cameraOn = newCam)
                        currentList[randomIndex] = updatedState
                        _members.value = currentList
                    }
                    1 -> {
                        // Shift action state (Focusing <> Break)
                        val states = listOf("Focusing 🗲", "Cozy break ☕", "Idle 💤")
                        val newAction = states.filter { it != targetPeer.actionState }.random()
                        val newTask = when (newAction) {
                            "Focusing 🗲" -> listOf(
                                "Solving math workbook Chapter 5 📊",
                                "Reviewing high-yield pathology cards 🩺",
                                "Writing research paper executive summary ✍️",
                                "Anki card review sprint 🧠"
                            ).random()
                            "Cozy break ☕" -> "Drinking green tea & resting eyes 🍵"
                            else -> "Stretching & refilling workspace water bottle 💧"
                        }
                        val updatedState = targetPeer.copy(actionState = newAction, currentTask = newTask)
                        currentList[randomIndex] = updatedState
                        _members.value = currentList

                        // Post update to chat
                        onNewMessage(
                            RoomMessageEntity(
                                roomId = roomId,
                                senderName = targetPeer.name,
                                message = if (newAction == "Focusing 🗲") {
                                    "Going into deep focus mode for: $newTask 🎯"
                                } else {
                                    "Taking a quick break! Rest is key to retention. ☕"
                                },
                                isSystem = false
                            )
                        )
                    }
                    2 -> {
                        // Peer peer achievements
                        val currentXp = targetPeer.xp + 50
                        val completedTask = targetPeer.currentTask
                        val updatedState = targetPeer.copy(xp = currentXp, currentTask = "Choosing next task... 📋")
                        currentList[randomIndex] = updatedState
                        _members.value = currentList

                        onNewMessage(
                            RoomMessageEntity(
                                roomId = roomId,
                                senderName = "System",
                                message = "🏆 ${targetPeer.name} finished task: \"$completedTask\" and gained +50 XP!",
                                isSystem = true
                            )
                        )

                        delay(1200)
                        onNewMessage(
                            RoomMessageEntity(
                                roomId = roomId,
                                senderName = targetPeer.name,
                                message = "Completed that block! Feels incredible. Let's stay disciplined everyone! 🙌",
                                isSystem = false
                            )
                        )
                    }
                    3 -> {
                        // Friendly encouragement messages
                        val inspirations = listOf(
                            "Consistency beats intensity! We got this. 💪",
                            "Remember to sit straight and stay hydrated! 🥤",
                            "Perfect session to lock in our learnings today! 🔥",
                            "Loving the lofi vibes in here. Total focus flow."
                        )
                        onNewMessage(
                            RoomMessageEntity(
                                roomId = roomId,
                                senderName = targetPeer.name,
                                message = inspirations.random(),
                                isSystem = false
                            )
                        )
                    }
                    4 -> {
                        // Toggle hand raised state
                        val newHand = !targetPeer.isHandRaised
                        val updatedState = targetPeer.copy(isHandRaised = newHand)
                        currentList[randomIndex] = updatedState
                        _members.value = currentList

                        onNewMessage(
                            RoomMessageEntity(
                                roomId = roomId,
                                senderName = "System",
                                message = if (newHand) {
                                    "✋ ${targetPeer.name} raised their hand in the session!"
                                } else {
                                    "🤚 ${targetPeer.name} lowered their hand."
                                },
                                isSystem = true
                            )
                        )
                    }
                }
            }
        }
    }

    fun stopSimulation() {
        simulationScope?.cancel()
        simulationScope = null
        _members.value = emptyList()
        activeRoomId = null
    }

    // Force random peer or any peer to make a system-triggered action
    fun forceMemberAction(roomId: String, actionText: String) {
        val current = _members.value
        val sender = if (current.isNotEmpty()) {
            current.random().name
        } else {
            "Co-Study Buddy"
        }
        onNewMessage(
            RoomMessageEntity(
                roomId = roomId,
                senderName = sender,
                message = actionText,
                isSystem = false
            )
        )
    }

    // Interactive social features!
    fun sendWaveToPeer(peerId: String, senderName: String) {
        val currentList = _members.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == peerId }
        if (index != -1) {
            val peer = currentList[index]
            currentList[index] = peer.copy(isWaved = true)
            _members.value = currentList

            activeRoomId?.let { rId ->
                // Visual system broadcast
                onNewMessage(
                    RoomMessageEntity(
                        roomId = rId,
                        senderName = "System",
                        message = "👋 You waved friendlily to ${peer.name}!",
                        isSystem = true
                    )
                )

                // Simulated delayed reply
                simulationScope?.launch {
                    delay(1200)
                    val greetingsReply = listOf(
                        "👋 Hey $senderName! Awesome seeing you here, let's crush our goals today!",
                        "👋 Hello $senderName! Sending great study focus vibes your way! ⭐",
                        "👋 Good session $senderName! Thanks for the wave!"
                    )
                    onNewMessage(
                        RoomMessageEntity(
                            roomId = rId,
                            senderName = peer.name,
                            message = greetingsReply.random(),
                            isSystem = false
                        )
                    )
                }
            }
        }
    }

    fun sendNudgeToPeer(peerId: String, senderName: String) {
        val currentList = _members.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == peerId }
        if (index != -1) {
            val peer = currentList[index]
            currentList[index] = peer.copy(isNudged = true, actionState = "Focusing 🗲")
            _members.value = currentList

            activeRoomId?.let { rId ->
                onNewMessage(
                    RoomMessageEntity(
                        roomId = rId,
                        senderName = "System",
                        message = "🎯 You nudged ${peer.name} to focus!",
                        isSystem = true
                    )
                )

                simulationScope?.launch {
                    delay(1200)
                    val nudgeReply = listOf(
                        "🎯 Oops, caught red-handed! 😂 Putting my phone on silent now! Back to study flow! 📚",
                        "🎯 Thanks $senderName! Time to lock back in. Appreciated!",
                        "🎯 Super focused now! Let's hit that Pomodoro interval together! ⏱️"
                    )
                    onNewMessage(
                        RoomMessageEntity(
                            roomId = rId,
                            senderName = peer.name,
                            message = nudgeReply.random(),
                            isSystem = false
                        )
                    )
                }
            }
        }
    }

    fun sendPraiseToPeer(peerId: String, senderName: String) {
        val currentList = _members.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == peerId }
        if (index != -1) {
            val peer = currentList[index]
            _members.value = currentList

            activeRoomId?.let { rId ->
                onNewMessage(
                    RoomMessageEntity(
                        roomId = rId,
                        senderName = "System",
                        message = "🌟 You sent motivational appreciation to ${peer.name}!",
                        isSystem = true
                    )
                )

                simulationScope?.launch {
                    delay(1200)
                    val praiseReply = listOf(
                        "🌟 Aww thank you so much, $senderName! You just made my day! 😭🙌",
                        "🌟 Encouragement received! Let's maintain this amazing study chain! 🔥",
                        "🌟 Studying alongside amazing peers like you makes this so much easier!"
                    )
                    onNewMessage(
                        RoomMessageEntity(
                            roomId = rId,
                            senderName = peer.name,
                            message = praiseReply.random(),
                            isSystem = false
                        )
                    )
                }
            }
        }
    }
}
