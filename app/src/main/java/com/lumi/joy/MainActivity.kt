package com.lumi.joy

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.lumi.joy.bridge.GameBoyJsBridge
import com.lumi.joy.engine.ChiptuneAudioSynthesizer
import com.lumi.joy.engine.GameEngineArchitect
import com.lumi.joy.engine.ProceduralGameSynthesizer
import com.lumi.joy.model.Cartridge
import com.lumi.joy.model.ChassisSkin
import com.lumi.joy.model.GameArchetype
import com.lumi.joy.model.PaletteMode
import com.lumi.joy.model.VoiceIntent
import com.lumi.joy.sandbox.SandboxProcessSupervisor
import com.lumi.joy.sandbox.UniversalSandboxManager
import com.lumi.joy.ui.cartridges.CartridgeShelfView
import com.lumi.joy.ui.console.GameBoyConsoleView
import com.lumi.joy.ui.console.TuningDeckView
import com.lumi.joy.ui.settings.ConsoleSettingsDialog
import com.lumi.joy.ui.theme.DmgButtonBurgundy
import com.lumi.joy.ui.theme.DmgScreenGreen
import com.lumi.joy.ui.theme.LumiJoyTheme
import com.lumi.joy.ui.voice.VoiceStudioView
import com.lumi.joy.voice.SpeechRecognitionService
import com.lumi.joy.voice.TextToSpeechService
import com.lumi.joy.voice.VoiceIntentParser
import kotlinx.coroutines.launch

enum class NavigationTab(val label: String, val icon: String) {
    PLAY("PLAY", "🕹️"),
    CREATE("STUDIO", "✨"),
    SHELF("SHELF", "📦"),
    TUNING("TUNING", "🎛️")
}

class MainActivity : ComponentActivity() {

    private lateinit var sandboxManager: UniversalSandboxManager
    private lateinit var audioSynth: ChiptuneAudioSynthesizer
    private lateinit var engineArchitect: GameEngineArchitect
    private lateinit var speechService: SpeechRecognitionService
    private lateinit var ttsService: TextToSpeechService
    private val voiceParser = VoiceIntentParser()

    private var activeWebView: WebView? = null

    private val requestAudioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Audio permission resolved
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request audio recording permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        // Initialize Services
        sandboxManager = UniversalSandboxManager(this)
        audioSynth = ChiptuneAudioSynthesizer()
        engineArchitect = GameEngineArchitect(sandboxManager)
        speechService = SpeechRecognitionService(this)
        ttsService = TextToSpeechService(this)

        setContent {
            LumiJoyTheme {
                MainAppScreen()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechService.destroy()
        ttsService.shutdown()
    }

    @Composable
    private fun MainAppScreen() {
        val scope = rememberCoroutineScope()

        var currentTab by remember { mutableStateOf(NavigationTab.PLAY) }
        var activeCartridge by remember { mutableStateOf<Cartridge?>(null) }
        var allCartridges by remember { mutableStateOf<List<Cartridge>>(emptyList()) }
        var chassisSkin by remember { mutableStateOf(ChassisSkin.DMG_ORIGINAL) }
        var activePalette by remember { mutableStateOf(PaletteMode.CLASSIC_DMG_GREEN) }
        var showCrtScanlines by remember { mutableStateOf(true) }
        var showSettingsDialog by remember { mutableStateOf(false) }
        var talkBackEnabled by remember { mutableStateOf(true) }
        var statusNarration by remember { mutableStateOf("Ready to play! Speak to create or modify games.") }

        val isListening by speechService.isListening.collectAsState()
        val interimTranscript by speechService.interimTranscript.collectAsState()
        val audioAmplitude by speechService.audioAmplitude.collectAsState()

        // JS Bridge
        val jsBridge = remember {
            GameBoyJsBridge(
                supervisor = sandboxManager.processSupervisor,
                audioSynth = audioSynth,
                onScoreUpdated = { score ->
                    activeCartridge?.let { cart ->
                        if (score > cart.highScore) {
                            val updated = cart.copy(highScore = score)
                            sandboxManager.saveCartridge(updated, "High Score Update")
                        }
                    }
                }
            )
        }

        // Supervisor Error Listener
        DisposableEffect(Unit) {
            sandboxManager.processSupervisor.setListener(object : SandboxProcessSupervisor.SupervisorListener {
                override fun onRuntimeErrorIntercepted(errorDescription: String, autoRecovered: Boolean) {
                    statusNarration = errorDescription
                    if (talkBackEnabled) ttsService.speak(errorDescription)
                }

                override fun onRecoverySnapshotRestored(restoredHtml: String) {
                    activeCartridge?.let { cart ->
                        val restored = cart.copy(htmlPayload = restoredHtml)
                        activeCartridge = restored
                    }
                }
            })
            onDispose {
                sandboxManager.processSupervisor.setListener(null)
            }
        }

        // Bootstrap Starter Cartridges if Empty
        LaunchedEffect(Unit) {
            val loaded = sandboxManager.loadAllCartridges()
            if (loaded.isNotEmpty()) {
                allCartridges = loaded
                activeCartridge = loaded.firstOrNull()
            } else {
                // Synthesize 4 starter games
                val synth = ProceduralGameSynthesizer()
                val starter1 = synth.synthesizeGame("Cyber Ninja Quest", GameArchetype.PLATFORMER)
                val starter2 = synth.synthesizeGame("Space Defender 89", GameArchetype.SPACE_SHOOTER)
                val starter3 = synth.synthesizeGame("Dungeon of Lumi", GameArchetype.DUNGEON_CRAWLER)
                val starter4 = synth.synthesizeGame("Turbo Kart Retro", GameArchetype.TURBO_RACING)

                sandboxManager.saveCartridge(starter1, "Starter Platformer")
                sandboxManager.saveCartridge(starter2, "Starter Space Shooter")
                sandboxManager.saveCartridge(starter3, "Starter Dungeon")
                sandboxManager.saveCartridge(starter4, "Starter Racing")

                val updatedList = listOf(starter1, starter2, starter3, starter4)
                allCartridges = updatedList
                activeCartridge = starter1
            }
            audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.BOOT_JINGLE)
        }

        // Voice Intent Execution Handler
        fun handleSpokenVoice(speech: String) {
            scope.launch {
                val intent = voiceParser.parse(speech)
                when (intent) {
                    is VoiceIntent.CreateGame -> {
                        statusNarration = "Forging ${intent.archetype.displayName} cartridge: \"${speech.take(30)}\"..."
                        if (talkBackEnabled) ttsService.speak("Forging your ${intent.archetype.displayName} game...")

                        val result = engineArchitect.createCartridgeFromVoice(speech, activePalette)
                        result.onSuccess { newCart ->
                            allCartridges = sandboxManager.loadAllCartridges()
                            activeCartridge = newCart
                            currentTab = NavigationTab.PLAY
                            audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.CARTRIDGE_INSERT)
                            audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.BOOT_JINGLE)
                            statusNarration = "Cartridge Flashed: ${newCart.title}! Ready, Player 1!"
                            if (talkBackEnabled) ttsService.speak("Cartridge Flashed! ${newCart.title} is loaded! Press start to play!")
                        }.onFailure { err ->
                            statusNarration = "Error synthesizing game: ${err.message}"
                            if (talkBackEnabled) ttsService.speak("Could not flash cartridge. Please try again.")
                        }
                    }

                    is VoiceIntent.MutateGame -> {
                        val current = activeCartridge
                        if (current != null) {
                            statusNarration = "Mutating cartridge with: \"${speech.take(30)}\"..."
                            val result = engineArchitect.mutateActiveCartridge(current, speech)
                            result.onSuccess { mutated ->
                                allCartridges = sandboxManager.loadAllCartridges()
                                activeCartridge = mutated
                                audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.POWERUP)
                                statusNarration = "Cartridge updated: ${mutated.description}"
                                if (talkBackEnabled) ttsService.speak("Cartridge updated! Enjoy the new powers!")
                            }.onFailure { err ->
                                statusNarration = "Mutation error: ${err.message}"
                            }
                        } else {
                            handleSpokenVoice("make a platformer game")
                        }
                    }

                    is VoiceIntent.Rewind -> {
                        val current = activeCartridge
                        if (current != null) {
                            val rewound = engineArchitect.rewindCartridge(current, intent.steps)
                            if (rewound != null) {
                                activeCartridge = rewound
                                allCartridges = sandboxManager.loadAllCartridges()
                                audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.REWIND_TAPE)
                                statusNarration = "Rewound time by ${intent.steps} step(s)! Restored version #${rewound.currentVersion}."
                                if (talkBackEnabled) ttsService.speak("Rewound time! Snapshot restored!")
                            } else {
                                statusNarration = "Already at the initial cartridge version."
                                if (talkBackEnabled) ttsService.speak("No earlier snapshots available.")
                            }
                        }
                    }

                    is VoiceIntent.ChangePalette -> {
                        activePalette = intent.palette
                        activeCartridge?.let { cart ->
                            activeCartridge = cart.copy(preferredPalette = intent.palette)
                        }
                        GameBoyJsBridge.applyPalette(activeWebView, intent.palette)
                        audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.BUTTON_TICK)
                        statusNarration = "Color Palette changed to ${intent.palette.displayName}."
                        if (talkBackEnabled) ttsService.speak("Palette set to ${intent.palette.displayName}.")
                    }

                    is VoiceIntent.TuneParameter, is VoiceIntent.GeneralChat -> {
                        statusNarration = "Heard: \"$speech\""
                        if (talkBackEnabled) ttsService.speak("Say make a game or add double jump to customize your cartridge.")
                    }
                }
            }
        }

        fun toggleMic() {
            if (isListening) {
                speechService.stopListening()
                audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.VOICE_STOP_CHIME)
            } else {
                audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.VOICE_START_CHIME)
                speechService.startListening { finalSpeech ->
                    handleSpokenVoice(finalSpeech)
                }
            }
        }

        Scaffold(
            bottomBar = {
                // Bottom Ergonomic Navigation Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF141418))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavigationTab.values().forEach { tab ->
                        val isSelected = currentTab == tab
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) DmgButtonBurgundy else Color.Transparent)
                                .clickable {
                                    audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.BUTTON_TICK)
                                    currentTab = tab
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${tab.icon} ${tab.label}",
                                color = if (isSelected) Color.White else Color(0xFFA0A0A0),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (currentTab) {
                    NavigationTab.PLAY -> {
                        GameBoyConsoleView(
                            activeCartridge = activeCartridge,
                            jsBridge = jsBridge,
                            chassisSkin = chassisSkin,
                            voiceTranscript = interimTranscript,
                            isListening = isListening,
                            audioAmplitude = audioAmplitude,
                            showCrtScanlines = showCrtScanlines,
                            onToggleMic = { toggleMic() },
                            onButtonEvent = { btn, isDown ->
                                GameBoyJsBridge.sendButtonEvent(activeWebView, btn, isDown)
                            },
                            onEjectCartridge = {
                                audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.CARTRIDGE_EJECT)
                                currentTab = NavigationTab.SHELF
                            },
                            onQuickVoiceAction = { quickPrompt ->
                                handleSpokenVoice(quickPrompt)
                            },
                            onRewindTriggered = {
                                handleSpokenVoice("rewind 1 step")
                            },
                            onPaletteCycleTriggered = {
                                val palettes = PaletteMode.values()
                                val nextIndex = (palettes.indexOf(activePalette) + 1) % palettes.size
                                val nextPalette = palettes[nextIndex]
                                activePalette = nextPalette
                                activeCartridge?.let { cart ->
                                    activeCartridge = cart.copy(preferredPalette = nextPalette)
                                }
                                GameBoyJsBridge.applyPalette(activeWebView, nextPalette)
                                audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.BUTTON_TICK)
                                statusNarration = "Palette: ${nextPalette.displayName}"
                            },
                            onWebViewCreated = { webView ->
                                activeWebView = webView
                            }
                        )
                    }

                    NavigationTab.CREATE -> {
                        VoiceStudioView(
                            isListening = isListening,
                            audioAmplitude = audioAmplitude,
                            transcript = interimTranscript,
                            statusNarration = statusNarration,
                            onToggleMic = { toggleMic() },
                            onArchetypeSelected = { archetype ->
                                handleSpokenVoice("make a ${archetype.displayName} game")
                            },
                            onInspirationPromptClicked = { prompt ->
                                handleSpokenVoice(prompt)
                            },
                            onRewindClicked = {
                                handleSpokenVoice("rewind 1 step")
                            }
                        )
                    }

                    NavigationTab.SHELF -> {
                        CartridgeShelfView(
                            cartridges = allCartridges,
                            activeCartridge = activeCartridge,
                            onSelectCartridge = { cart ->
                                audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.CARTRIDGE_INSERT)
                                audioSynth.play(ChiptuneAudioSynthesizer.SoundFx.BOOT_JINGLE)
                                activeCartridge = cart
                                currentTab = NavigationTab.PLAY
                            },
                            onDeleteCartridge = { cart ->
                                sandboxManager.deleteCartridge(cart.id)
                                allCartridges = sandboxManager.loadAllCartridges()
                                if (activeCartridge?.id == cart.id) {
                                    activeCartridge = allCartridges.firstOrNull()
                                }
                            },
                            onCreateNewClicked = {
                                currentTab = NavigationTab.CREATE
                            }
                        )
                    }

                    NavigationTab.TUNING -> {
                        TuningDeckView(
                            activePalette = activePalette,
                            onPaletteChanged = { pal ->
                                activePalette = pal
                                GameBoyJsBridge.applyPalette(activeWebView, pal)
                            },
                            showCrtScanlines = showCrtScanlines,
                            onCrtScanlinesToggled = { showCrtScanlines = it },
                            onQuickTuneSpoken = { voiceMutation ->
                                handleSpokenVoice(voiceMutation)
                            }
                        )
                    }
                }

                if (showSettingsDialog) {
                    ConsoleSettingsDialog(
                        currentSkin = chassisSkin,
                        onSkinSelected = { chassisSkin = it },
                        talkBackEnabled = talkBackEnabled,
                        onTalkBackToggled = { talkBackEnabled = it },
                        onDismiss = { showSettingsDialog = false }
                    )
                }
            }
        }
    }
}
