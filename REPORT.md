# StudySphere — Conceptual and Technical Project Report

StudySphere is a modern virtual study platform that helps students and professionals study together in real-time. By combining silent virtual study rooms, dynamic focus timers, accountability tools, visual themes, and game-like progression, StudySphere provides an engaging, distraction-free environment for deep learning.

---

## 1. Project Aim & Purpose

### The Core Problem
Many students struggles with isolation, procrastination, and distraction when studying alone at home. Traditional study tools (like simple solo stopwatch apps) lack real-time human connection and accountability.

### Our Solution
StudySphere provides a quiet, friendly, and visually beautiful online library. 
- **Aim**: To make studying pleasant, structured, and collaborative.
- **Purpose**: To provide students with standard global "body doubling" spaces (where seeing someone else work motivates you to do the same) and help them establish consistent learning habits.

---

## 2. User Roles & Personas

To guide our product design, we identify three primary roles:

### A. The Lone Scholar (Solo Focused User)
- **Profile**: A student preparing for long, intense examinations (such as Medical Boards, university exams, or Civil Services).
- **Primary Need**: Simple, high-quality, distraction-free study timers with progress logging to analyze their habits over time.
- **Key Modules**: Solo Pomodoro Timer, Habit/Study History Graph, custom visual themes.

### B. The Collaborative Learner (Group Focused User)
- **Profile**: High school or university students who feel isolated studying by themselves and want to share their progress.
- **Primary Need**: Real-time group study rooms, shared synced timers, and motivation milestones to feel connected.
- **Key Modules**: Public & Private Study Rooms, Live Chat, and a Shared Community Feed.

### C. The Goal-Oriented Learner (Gamified User)
- **Profile**: A student who needs visual progress, rewards, and milestones to stay consistent.
- **Primary Need**: Structured tasks lists, streaks tracking, leveling up, and points rewards.
- **Key Modules**: Constellation Milestones, Badges Achievements, and the Global Leaderboard.

---

## 3. Core Modules & Functionalities

StudySphere is split into several friendly modules:

### Module 1: Virtual Study Rooms
*   **Purpose**: Live, interactive rooms representing virtual library tables where users study together side-by-side.
*   **Key Functionalities**:
    *   **Public/Category Lobbies**: Sorted by group types (e.g. High School, coding, medical, university).
    *   **Private Lobbies**: Invite-only study rooms created via custom room-codes (password PINs) for friends or study partners.
    *   **Camera Rules**: Configurable status definitions (e.g., Camera Muted or Camera Mandatory) supporting focus-integrity policies.
    *   **Connection Status Indicator**: Displays real-time status (Online, Offline Work Mode, or Reconnecting) automatically.

### Module 2: Time Management (Pomodoro Engine)
*   **Purpose**: A scientifically-backed study timer configured directly inside study rooms to divide work blocks into productive segments.
*   **Key Functionalities**:
    *   **Flexible Timer**: Standard 25-minute study intervals followed by 5-minute break timers.
    *   **Shared Room Sync**: Timers sync across rooms to let participants study and take breaks simultaneously.
    *   **Ambient Soundscapes**: Built-in sound selectors (Cozy Rain, Lofi Beats, Synthwave) to block out background noise.

### Module 3: Gamified Progression & XP Engine
*   **Purpose**: Motivation loops to reward minutes studied with virtual currency, points, and ranks.
*   **Key Functionalities**:
    *   **XP Progression Tracker**: Earn points for every second studied, unlocking new scholar ranks (Beginner to Master).
    *   **Daily Goals & Analytics**: Set target hours and task counts with beautiful monthly/weekly visual logs.
    *   **Badges Showcase**: Shiny cards rewarding specific behaviors (e.g., Early Bird, Night Owl, or 7-Day Streaks).
    *   **Celestial Milestone Path**: Interactive star constellation mapping that lights up as the user completes objectives.

### Module 4: Integrated AI Coach (Gemini API)
*   **Purpose**: A local AI partner supporting instant planning, summaries, and customized study material creation.
*   **Key Functionalities**:
    *   **AI Coach Chat**: Generates real-time motivational feedback and learning guidance based on study stats.
    *   **Notes Summarizer**: Instantly extracts key points and takeaways from text or copy-pasted reading material.
    *   **Quiz Generator**: Automatically creates interactive study cards and flashcards based on notes.

### Module 5: Community Feed & Social Buddies
*   **Purpose**: Social support network allowing people to share wins, follow study progress, and invite each other to study tables.
*   **Key Functionalities**:
    *   **Activity Feed**: Simple post creations sharing major milestones, newly unlocked constellations, or daily goals.
    *   **Direct Invites**: Send invitations to online friends to join live study desks.

---

## 4. Key Technical & Architectural Pillars

StudySphere is built upon modern, industry-standard Android guidelines:

1.  **UI Framework (Jetpack Compose)**: Designed using a fully-responsive Material 3 theme. Supports dynamic layouts, edge-to-edge window displays, custom canvas animations, and interactive gesture components.
2.  **Architecture (MVVM + State Sharing)**: Decoupled view-models manage screen transitions and state updates using structured state-flows (`StateFlow`), keeping business logic safe from layout updates.
3.  **Local Persistence (Room Database)**: Daily logs, task states, custom room configurations, and achievements persist locally so students can work entirely offline in "Offline Cache Mode".
4.  **Flexible Synchronization**: Supports both local caching and live WebSocket/WebSocket emulation, ensuring study history is synced seamlessly when back online.
5.  **Secure Secret Management**: API keys and model credentials (e.g., Google Gemini endpoints) are kept secure using Android build configurations instead of being hardcoded in plain-text code.

---

## 5. Implementation Roadmap Status

StudySphere's multi-phase rollout is structured for long-term engagement:

*   **Phase 1 (MVP - Complete)**: High-quality User Onboarding, Profile customization, Pomodoro tracking, Star Constellation Milestones, and core Badges rewards.
*   **Phase 2 (Environment & Style - Complete)**: Chronotype orbits customization (Morning, Night, Balanced circadian indicators), user-selected room themes (Cosmic Slate, Dark Slate, Safe Green), and low-noise ambient ambient soundscapes.
*   **Phase 3 (Rooms & Social Core - Active)**: Live room directory setups, local Room-backed private lobbies, shared accountability stats, and integrated Gemini AI Study Assistants.
