# StudySphere — Complete App Planning & Technical Screen Architecture

StudySphere is designed as a **focus-first realtime productivity ecosystem** rather than a social media app. The interface is optimized to feel:
*   **Calm**: Utilizing generous negative space, smooth fade-in entry transitions, and deep eye-safe navy/slate colors.
*   **Minimal**: Removing unnecessary chat bubbles, blinking banners, or visual noise.
*   **Immersive**: Direct focus timers, full-screen options, and glowing ambient halos indicating flow states.
*   **Low-Friction**: Allowing one-click join rooms and instant offline caching.
*   **Emotionally Supportive**: Subtle breathing mechanics to prevent burnout and soft star constellations for rank tracking.

---

## 1. Global Application Structure (Bottom Navigation)

We implement a modern **Standard Bottom Navigation Bar** layout containing 5 core destinations. The navigation graph uses type-safe Compose Navigation routes, and each tab acts as an isolated backstack.

```text
 ┌───────────────────────────────────────────────────┐
 │             Top Edge-to-Edge Status               │
 ├───────────────────────────────────────────────────┤
 │                                                   │
 │               Immersive Screen Area               │
 │                                                   │
 ├───────────────────────────────────────────────────┤
 │  Home  |  Rooms  |  Solo Focus  |  Social  |  Me  │
 └───────────────────────────────────────────────────┘
```

*   **Top Edge-to-Edge**: Programmed via `enableEdgeToEdge()` on startup, with status bar padding selectively offset using `.statusBarsPadding()` or `.safeDrawingPadding()`.
*   **Bottom Navigation**: Explicitly styled with Material 3 `NavigationBar` with consistent active-state background indicators (pills) and protected from overlapping system gesture guides via `.navigationBarsPadding()`.

---

## 2. Tab Schema Details

| Tab Icon & Label | Purpose & View Content | Primary Micro-Interactions |
| :--- | :--- | :--- |
| **Home** | Personal productivity headquarters and daily schedules | Visual daily progress wheels, active streak tracking cards, and quick-continue action hooks. |
| **Rooms** | Live virtual desks and group co-study lobbies | Fast room categorization, searchable lists, active participant grids, and real-time counters. |
| **Focus** | Deep-focus solo Pomodoro timer with ambient loops | Direct sliding dials to scale duration, animated respiratory guides, and cozy sound engines. |
| **Social** | Passive accountability, buddylist milestones, and ranking | Global leaderboard standings, passive buddy status indicators, and streak triggers. |
| **Profile** | Celestial milestone orbits and personal chronological logs | Holographic constellation rank pathing, daily chronotype preference selectors, and session history cards. |

---

## 3. Screen-by-Screen Technical Architecture

### SCREEN 1 — Splash Screen
*   **Purpose**: Immediate branding, secure auth state detection, and local Room cache validation.
*   **UI / Layout**: A centered SVG `StudySphere` starry compass icon with a soft cosmic background gradient.
*   **Transition**: Fade-in entrance animation lasting exactly 450ms.
*   **State Logic**: Checks Supabase persistence tokens and local session configuration records. Automatically boots into the **Home Dashboard** if the session is alive, otherwise transfers control to the **Welcome Screen**.

---

### SCREEN 2 — Onboarding Flow
*   **Purpose**: Introduces users to the platform's core identity.
*   **Interface Schema**: A horizontal swipe carousel powered by Compose standard pager components (`HorizontalPager`).
*   **Carousel Layout**:
    1.  **Welcome**: Deep explanation of "body doubling", passive accountability, and silent study rules.
    2.  **Select Goals**: Interactive toggle pills to choose subjects (e.g., Coding 💻, Exams 📝, Reading 📚, Languages 🌐).
    3.  **Circadian Preferences**: Selection of daily peak chronotypes (**Aurora Solaris** morning routine, **Lumina Nocturna** night routine, or **Balanced Solar** daily schedule).
    4.  **Reminders & Permissions**: Opt-in setup for study alerts and browser-integrated local system reminders.
    5.  **Camera Philosophy**: Clean outline explaining that cameras are optional and used specifically for workspace visual accountability.

---

### SCREEN 3 — Authentication
*   **Purpose**: Secure account creation or sign-in with clear distinction between local/offline caching and Supabase live setups.
*   **OTP Signup Removal (Supabase Link Configuration)**:
    *   **The Change**: The traditional code input step (`OTP_VERIFY`) has been converted into a friendly **In-Inbox Verification Warning**.
    *   **The Flow**: Upon entering register credentials, users are dispatched an implicit secure magic link directly to their inbox from Supabase. The app instructs them to check their inbox, click the link, and then proceed directly into the main application. No manual 6-digit confirmation codes are necessary.
*   **UI Layout**: Minimalist centered card displaying input fields for username, email, and password. Features a "🔑 Continue with Google" secure button, "Sign In Now" action button, and fallback "Guest Pass" offline access.

---

### SCREEN 4 — Home Dashboard
*   **Purpose**: The central starting point showing your progress for the day.
*   **Grid layout**:
    1.  **Header Row**: Personalized greeting with chronotype graphics paired with a streak counter.
    2.  **Today's Focus Status Card**: Interactive round progress gauge representing compiled daily target hours.
    3.  **Real-Time Online Buddies Horizontal Row**: Shows active profiles currently in focus rooms with small pulsing flow rings.
    4.  **AI Focus Insights**: Dynamic insights from Gemini (e.g., *"You study with 22% more focus in Lumina Nocturna hours. Consider booking a session tonight."*).
    5.  **Direct Quick Join**: High-contrast, wide action button placing the user instantly in the most crowded public focus room fitting their goals.

---

### SCREEN 5 — Rooms Discovery Screen
*   **Purpose**: The virtual lobby catalog or digital study halls lobby.
*   **UI Architecture**:
    *   **Search**: Clean text-input field filtering rooms and hosts dynamically on key-press.
    *   **Filter Pill Row**: Horizontal tags selecting visible items based on Category, Visibility (Public vs. Private), and intensity parameters.
    *   **Room Directory**: Vertical scrolling grid of semi-transparent Material 3 `Card` configurations. Each displays:
        *   Host's custom title (e.g. *"Cozy Coffee & UPSC Prep"*)
        *   Count of active seats occupied (e.g. *"8 / 12 studying"*)
        *   Synced room countdown status indicating current Pomodoro phase.
        *   Camera policy details (e.g., Camera Muted / Camera Mandatory).

---

### SCREEN 6 — Live Virtual Study Room
*   **Purpose**: The immersive cooperative workspace representing interactive "study desk" tables.
*   **Structural Grid Layout**:
    *   **Synced Banner Progress (Header)**: Displays the global active count and synchronized timer phase ("Focus Hour" in orange or "Break Hour" in serene turquoise).
    *   **Body-Doubling Grid**: `LazyVerticalGrid` representing participant video cards and custom avatars.
    *   **Presence Glow Indicators**: Cards render beautiful pulsing neon borders indicating state tracking:
        *   `🟢 Pulsing Green`: Actively focusing inside the productive Pomodoro block.
        *   `🟡 Solid Amber`: Resting inside the synchronized break interval.
        *   `⚪ Calming Slate`: Idle or out of visual focus window.
    *   **Bottom Console Row**: Integrated icon buttons to control camera feeds, toggle microphone mute limits, trigger emoji expressions, send high-contrast **Focus Waves** to buddies, and exit safely.

---

### SCREEN 7 — Solo Focus Mode
*   **Purpose**: High-aesthetic, distraction-free solo immersion.
*   **UI / Layout**:
    *   **Canvas Timer Circle**: High-resolution centered circular gauge showing countdown progress in high-contrast display typography.
    *   **Task Goal Banner**: A clean, single text card displaying the active task.
    *   **Embedded Exoplayer Loop**: Accessible media selector to cycle ambient background channels (Serene Rain, Lo-fi Library, Synth Wave) supporting offline audio streaming.
    *   **Slide-to-Exit Trigger**: A secure slider gesture preventing accidental taps from breaking the focus streak.

---

### SCREEN 8 — Break Recovery Screen
*   **Purpose**: Visual guide transitioning work blocks into stress-releasing intervals to prevent burnout.
*   **Main Component**: A central vector breathing circle that scales smoothly (4s inhale, 4s hold, 4s exhale, 4s hold) following standard pranayama breathing patterns.
*   **Support Blocks**: Water trackers, muscle stretching recommendations, and break timers.

---

### SCREEN 9 — Social Leaderboard Screen
*   **Purpose**: Low-friction accountability panel without standard feed comments or image sharing distraction loops.
*   **Main Modules**:
    *   **Global Rank standings**: Simple scrolling ladder showing weekly focus hours logged. Holds top 50 participants with custom avatars.
    *   **Achievement Badges Row**: Highlights users who unlocked premium titles (e.g., *"Star Alignment Master"*, *"Consistently Centered"*, *"Daybreak Scholar"*).
    *   **Passive Buddy nudges**: Lets users see what rooms their classmates are currently working in, with direct invite widgets.

---

### SCREEN 10 — Profile & Progression Orbit
*   **Purpose**: Visually mapping rank advancements and long-term milestones.
*   **Progression Map**:
    *   **Interactive Star Constellation**: A vector Canvas mapping star milestones. Each node lights up in glowing gold as the user earns XP (e.g., Level 1 "Initiate", Level 3 "Philosopher", Level 5 "Master Celestial").
*   **Statistical Charts**:
    *   Vico-backed clean focus hour graphs rendering daily learning distribution patterns.
*   **Preference Ring**: Custom border colors (Cosmic Slate, Dark Slate, Safe Green) representing chosen study schedules.

---

### SCREEN 11 — Application Settings
*   **Purpose**: Technical configurations and permission overrides.
*   **Inputs List**:
    *   **General**: Dark mode, locale language overlays, and default timezone overrides.
    *   **Focus**: Custom default Pomodoro block parameters (e.g. 50/10 intervals).
    *   **Sensor Controls**: Hardware camera and microphone permissions toggles.
    *   **Integrative Account Rules**: Password resets, Supabase sync configurations, and local database cache purges.

---

### SCREEN 12 — Create Study Room Configurator
*   **Purpose**: Create tailored workspaces instantly.
*   **Inputs**: Room Name, Subject Tag, Seat Capacity Limits (max 20), Privacy Level (Public or Private PIN needed), Camera Requirements, and Timer Mode (Synced global or Custom solo).

---

### SCREEN 13 — Session History Audit Screen
*   **Purpose**: Detailed chronological log of user activity.
*   **Format**: A streamlined timeline list. Cards are organized by date and detail:
    *   Focus session category (e.g., "Coding study block")
    *   Total focused duration in minutes
    *   XP and rewards unlocked
    *   Study partner names present inside the lobby space.

---

## 4. Recommended Design & UX Rules (Do's & Don'ts)

### ✅ **DO'S**:
*   Use premium custom display fonts (e.g., Space Grotesk) paired with accessible mono fonts (e.g., JetBrains Mono) for status values.
*   Adhere strictly to 48dp+ minimal tap heights for all actions.
*   Render subtle animations for timers and breathing metrics.
*   Maintain clean, generous margins spanning 16dp and 24dp along screen borders.

### ❌ **DON'TS**:
*   No standard direct-messaging chats or message threads inside active focus blocks.
*   No blinking marketing banners or flashy animations.
*   Never use flat gray color values or solid white backgrounds; prioritize deep slate gradients.
