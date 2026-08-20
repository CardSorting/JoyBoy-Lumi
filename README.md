<div align="center">

# ⚡ LUMI-JOY

### **The Autonomous Voice-Powered GameBoy Android Native App**

*A nostalgic, high-performance Game Boy handheld console for Android where non-technical players forge, play, and evolve complete 8-bit video games **purely through voice commands** — with zero exposure to raw code.*

[![Android](https://img.shields.io/badge/Android-Native%20Compose-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Zero Code](https://img.shields.io/badge/Zero--Code-Voice%20Only-FF007F?style=for-the-badge)](#-zero-code-voice-studio)
[![GameBoy 60FPS](https://img.shields.io/badge/GameBoy-60%20FPS%20Canvas-8BAC0F?style=for-the-badge)](#-authentic-gameboy-handheld-experience)
[![Hardened Sandbox](https://img.shields.io/badge/Sandbox-Zero--Trust%20Security-00F0FF?style=for-the-badge)](#-hardened-zero-trust-sandboxing)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue?style=for-the-badge)](LICENSE)

<br/>

| **Getting Started** | **Console Ergonomics** | **Voice AI Studio** | **Sandboxing Suite** |
|---|---|---|---|
| 🚀 [Quick Build](#-quick-build--install) | 🎮 [Handheld Shell](#-authentic-gameboy-handheld-experience) | 🎙️ [Voice Studio](#-zero-code-voice-studio) | 🛡️ [Zero-Trust Sandbox](#-hardened-zero-trust-sandboxing) |
| 🎛️ [Tuning Deck](#-retro-tuning-deck) | 📦 [Cartridge Shelf](#-3d-cartridge-shelf--library) | 🔊 [8-Bit Chiptune](#-native-8-bit-chiptune-synthesizer) | ⏪ [Voice Rewind](#-instant-voice-rewind--time-travel) |

---

</div>

## 🌟 Why LUMI-JOY is a Game Changer

| Feature | What It Does | Why Players Love It |
|---|---|---|
| 🎙️ **Voice-Only Game Creation** | Speak any game idea aloud (*"Make a ninja platformer with shurikens and cloud jumps"*) | **Zero Code Guarantee**: No terminals, no syntax errors, no IDE clutter. |
| 🕹️ **Authentic GameBoy Console** | Physical tactile D-Pad, 28° angled A/B buttons, START/SELECT, speaker grilles, and dot-matrix LCD | Real retro handheld nostalgia with tailored human thumb arc ergonomics. |
| 📳 **Tactile Haptic Waveforms** | Distinct haptic vibrations for D-Pad steps, button depressions, and cartridge clunks | Touch feels tactile and physical on mobile glass. |
| 🛡️ **Hardened Sandbox** | Ported from `LUMI-DESKTOP` with path boundary guards and 60 FPS loop supervisors | Games never freeze or crash the phone; auto-heals bad states seamlessly. |
| ⏪ **Instant Voice Rewind** | Say *"Rewind 1 step"* or press `Select+B` to undo any change | Fearless experimentation with full revision time-travel. |
| 🔊 **Chiptune AudioTrack Synth** | Native 8-bit square waves, noise explosions, and Game Boy boot jingles | Authentic retro chiptune audio generated in real-time. |

---

## 🎮 Authentic GameBoy Handheld Experience

LUMI-JOY recreates the iconic handheld console with pixel-perfect attention to detail:

```
╔══════════════════════════════════════════════════════════════╗
║  ⚡ LUMI-JOY GAME SYSTEM                        🔋 [●●●●]     ║
╠══════════════════════════════════════════════════════════════╣
║  ┌────────────────────────────────────────────────────────┐  ║
║  │  👾 PIXEL CRT DISPLAY (160x144 Nearest-Neighbor)       │  ║
║  │                                                        │  ║
║  │   [👾]   ⭐ SCORE: 00420   ❤️ ❤️ ❤️                     │  ║
║  │   [🏃] -> [📦]                                         │  ║
║  │                                                        │  ║
║  │  🎙️ "Added double jump and coin magnet!" (Voice Bubble) │  ║
║  └────────────────────────────────────────────────────────┘  ║
║                                                              ║
║   [🌿 DMG] [📺 CRT] [🎛️ TUNING]              [🎙️ VOICE ORB]  ║
║                                                              ║
║          ▲                                   ( B )           ║
║      ◄   ●   ►                                      ( A )    ║
║          ▼                                                   ║
║                                                              ║
║               [ SELECT ]          [ START ]                  ║
║                                                              ║
║    ≡≡≡ SPEAKER GRILLE ≡≡≡              ░░░░░░ CARTRIDGE SLOT ║
╚══════════════════════════════════════════════════════════════╝
```

### 🎨 Handheld Chassis Customization
- **DMG-01 Classic Off-White** (Nostalgic textured matte with burgundy buttons)
- **Atomic Purple** (Translucent chassis revealing PCB traces and gold contacts)
- **Game Boy Color Teal & Berry** (Vibrant 90s handheld styling)
- **Pocket Brushed Silver** (Sleek aluminum aesthetic)
- **Cyberpunk Stealth OLED** (Black body with neon glowing buttons)

---

## 🎙️ Zero-Code Voice Studio

Non-technical users create and mutate games using everyday conversational speech:

### 1. Game Creation Prompts
- *"Make a space defender game with laser powerups and giant alien bosses"*
- *"Create a ninja platformer where I jump on clouds and throw shurikens"*
- *"Build a monster dungeon crawler where I find golden keys to unlock chests"*
- *"Make a fast highway racer with nitro boost and competitor cars"*

### 2. Live Game Mutation Prompts
- *"Make my hero run twice as fast and jump higher"*
- *"Add double jump and coin magnet"*
- *"Give me 5 lives and maximum hearts"*
- *"Add a giant boss with a health bar at the end"*

### 3. Palette & Aesthetic Prompts
- *"Switch screen to classic green DMG"*
- *"Turn on Cyber Neon mode"*
- *"Switch to black and white Pocket mode"*
- *"Turn on Amber CRT monitor"*

---

## 🛡️ Hardened Zero-Trust Sandboxing (LUMI-DESKTOP Architecture)

Ported directly from **`LUMI-DESKTOP`** and **`LUMI-NEW`**:

```mermaid
graph TD
    Voice[🎙️ Spoken Voice Command] --> Parser[VoiceIntentParser]
    Parser --> Architect[GameEngineArchitect: LUMI-NEW Monolith]
    Architect --> Synth[ProceduralGameSynthesizer: 8 Archetypes]
    
    subgraph Sandbox [LUMI-DESKTOP Hardened Zero-Trust Sandbox]
        Synth --> Guard[PathBoundaryGuard: Storage Lock]
        Guard --> SecScan[StaticSecurityScanner: AST & Safety Auditing]
        SecScan --> Quota[SandboxDiskQuotaManager: 5MB Cap & Auto-GC]
        Quota --> Ledger[SandboxProvenanceLedger: Shadow Commits & /rewind]
        Ledger --> Supervisor[SandboxProcessSupervisor: 60 FPS Watchdog]
    end

    Sandbox --> Cartridge[Flashed Game Cartridge .lumicart]
    Cartridge --> Screen[GameBoy Screen Canvas]
    Controls[Tactile D-Pad & A/B Buttons] --> Bridge[GameBoyJsBridge]
    Bridge --> Screen
    Screen --> SynthAudio[Native Chiptune AudioTrack]
    Architect --> TTS[Companion AI Voice Talk-Back]
```

1. **`PathBoundaryGuard`**: Restricts all ROM cartridges and game scripts strictly inside `context.filesDir/sandbox/cartridges/`, rejecting path traversal (`../`).
2. **`StaticSecurityScanner`**: AST token & regex safety scanner blocking unauthorized network fetches, cookies, local storage hijacking, or infinite non-frame loops.
3. **`SandboxDiskQuotaManager`**: Enforces strict 5MB per cartridge quota with automatic orphan asset cleanup.
4. **`SandboxProcessSupervisor` & `RuntimeIntegrityWatchdog`**: 60 FPS frame loop watchdog. If a script throws an unhandled error, it catches the error in the native layer and auto-recovers to the previous stable snapshot.
5. **`SandboxProvenanceLedger`**: Records immutable shadow commits for every voice iteration, powering instant 1-step or multi-step `/rewind`.

---

## 📦 3D Cartridge Shelf & Library

Every game is saved as a virtual Game Boy Cartridge (`.lumicart`):
- Custom generated pixel label art & genre stamps
- High score records & playtime tracker
- 1-Tap spring insertion and ejection with authentic mechanical sound effects
- Pre-loaded with 4 starter games (*Cyber Ninja Quest*, *Space Defender 89*, *Dungeon of Lumi*, *Turbo Kart Retro*)

---

## 🚀 Quick Build & Install

```bash
# 1. Clone or navigate to LUMI-JOY
cd /Users/bozoegg/Desktop/LUMI-JOY

# 2. Run unit & sandbox verification tests
./gradlew testDebugUnitTest

# 3. Assemble the Debug APK
./gradlew assembleDebug

# 4. Install onto connected Android device or emulator
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 📜 License & Acknowledgments
- Dedicated to the open-source retro gaming and AI developer community.
- Built with love by **William Andrew Cruz** (`bozoegg` / `CardSorting`).
- Apache-2.0 License.
