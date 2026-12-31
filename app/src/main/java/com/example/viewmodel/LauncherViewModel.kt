package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CopilotModelChoice
import com.example.ai.CopilotRolePreset
import com.example.ai.GeminiCopilotRepository
import com.example.core.HapticEngine
import com.example.core.LauncherPreferences
import com.example.core.SystemController
import com.example.core.SystemTelemetry
import com.example.data.AuthResult
import com.example.data.GoogleAuthHelper
import com.example.data.LauncherCloudRepository
import com.example.ml.AppPredictionEngine
import com.example.ml.SmartStackRecommendation
import com.example.model.ActiveOverlay
import com.example.model.AirDropState
import com.example.model.AppCategory
import com.example.model.AppId
import com.example.model.FocusMode
import com.example.model.FolderData
import com.example.model.LauncherSettings
import com.example.model.NoteEntry
import com.example.model.ReminderEntry
import com.example.physics.GyroParallaxEngine
import com.example.physics.GyroParallaxState
import com.example.system.HardwareEnvironmentState
import com.example.system.HardwareSensorMonitor
import com.example.system.ResourceMetrics
import com.example.system.ResourceOptimizationEngine
import com.example.ui.apps.CloudSyncUiState
import com.example.ui.apps.CopilotChatMessage
import com.example.ui.spotlight.SpotlightAiState
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "LauncherViewModel"

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = LauncherPreferences(application)
    val haptics = HapticEngine(application)
    val systemController = SystemController(application)
    private val aiRepository by lazy { runCatching { GeminiCopilotRepository() }.getOrNull() }
    private val cloudRepository by lazy { runCatching { LauncherCloudRepository(application) }.getOrNull() }
    private val auth by lazy { runCatching { FirebaseAuth.getInstance() }.getOrNull() }

    // Section 15–18 OS Engine modules
    val hardwareMonitor = HardwareSensorMonitor(application)
    val resourceOptimizer = ResourceOptimizationEngine(application)
    val predictionEngine = AppPredictionEngine(application)
    val gyroEngine = GyroParallaxEngine(application)

    private val _settings = MutableStateFlow(LauncherSettings())
    val settings: StateFlow<LauncherSettings> = _settings.asStateFlow()

    val telemetry: StateFlow<SystemTelemetry> = systemController.telemetry
    val hardwareState: StateFlow<HardwareEnvironmentState> = hardwareMonitor.state
    val resourceMetrics: StateFlow<ResourceMetrics> = resourceOptimizer.metrics
    val gyroState: StateFlow<GyroParallaxState> = gyroEngine.state

    private val _splashVisible = MutableStateFlow(true)
    val splashVisible: StateFlow<Boolean> = _splashVisible.asStateFlow()

    private val _cloudState = MutableStateFlow(
        CloudSyncUiState(
            signedInEmail = auth?.currentUser?.email,
            signedInName = auth?.currentUser?.displayName
        )
    )
    val cloudState: StateFlow<CloudSyncUiState> = _cloudState.asStateFlow()
    private var cloudListenersJob: Job? = null

    private val _predictedApps = MutableStateFlow(predictionEngine.predictTopApps(limit = 4))
    val predictedApps: StateFlow<List<AppId>> = _predictedApps.asStateFlow()

    private val _smartStack = MutableStateFlow(predictionEngine.adaptiveDockRecommendation(false))
    val smartStack: StateFlow<SmartStackRecommendation> = _smartStack.asStateFlow()

    private val _overlay = MutableStateFlow<ActiveOverlay>(ActiveOverlay.None)
    val overlay: StateFlow<ActiveOverlay> = _overlay.asStateFlow()

    private val _jiggleMode = MutableStateFlow(false)
    val jiggleMode: StateFlow<Boolean> = _jiggleMode.asStateFlow()

    private val _islandExpanded = MutableStateFlow(false)
    val islandExpanded: StateFlow<Boolean> = _islandExpanded.asStateFlow()

    private val _isPlayingMusic = MutableStateFlow(false)
    val isPlayingMusic: StateFlow<Boolean> = _isPlayingMusic.asStateFlow()

    // Focus timer state
    private val _timerTotal = MutableStateFlow(25 * 60)
    val timerTotal: StateFlow<Int> = _timerTotal.asStateFlow()
    private val _timerRemaining = MutableStateFlow(25 * 60)
    val timerRemaining: StateFlow<Int> = _timerRemaining.asStateFlow()
    private val _timerRunning = MutableStateFlow(false)
    val timerRunning: StateFlow<Boolean> = _timerRunning.asStateFlow()
    private var timerJob: Job? = null

    // Notes & Reminders
    private val _notes = MutableStateFlow(
        listOf(
            NoteEntry("n1", "MLS Glass Preset", "Titanium Silk + Liquid Glass spring (stiffness 380, damping 0.72).", "Today"),
            NoteEntry("n2", "Control Center Tips", "Swipe down from top-right or tap the battery icon to pull down real torch, brightness, and volume controls.", "Today")
        )
    )
    val notes: StateFlow<List<NoteEntry>> = _notes.asStateFlow()

    private val _reminders = MutableStateFlow(
        listOf(
            ReminderEntry("r1", "Test water-spring folder opening", false, "blue"),
            ReminderEntry("r2", "Try Spotlight Flash-Lite quick answers", false, "orange"),
            ReminderEntry("r3", "Switch wallpaper in MLS Settings", true, "green")
        )
    )
    val reminders: StateFlow<List<ReminderEntry>> = _reminders.asStateFlow()

    // Spotlight AI state
    private val _spotlightAiState = MutableStateFlow<SpotlightAiState>(SpotlightAiState.Idle)
    val spotlightAiState: StateFlow<SpotlightAiState> = _spotlightAiState.asStateFlow()
    private var spotlightJob: Job? = null

    // Copilot chat state
    private val _chatMessages = MutableStateFlow<List<CopilotChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<CopilotChatMessage>> = _chatMessages.asStateFlow()
    private val _chatGenerating = MutableStateFlow(false)
    val chatGenerating: StateFlow<Boolean> = _chatGenerating.asStateFlow()
    private val _modelChoice = MutableStateFlow(CopilotModelChoice.HYDROGEN)
    val modelChoice: StateFlow<CopilotModelChoice> = _modelChoice.asStateFlow()
    private val _rolePreset = MutableStateFlow(CopilotRolePreset.ASSISTANT)
    val rolePreset: StateFlow<CopilotRolePreset> = _rolePreset.asStateFlow()
    private val chatHistory = mutableListOf<Content>()
    private var chatJob: Job? = null

    init {
        viewModelScope.launch {
            var initializedSplash = false
            prefs.settingsFlow.collect { loaded ->
                _settings.value = loaded
                haptics.enabled = loaded.hapticsEnabled
                haptics.intensity = loaded.hapticIntensity
                if (!initializedSplash) {
                    initializedSplash = true
                    _splashVisible.value = loaded.showCreatorSplash
                }
                if (loaded.privacyGyroEnabled && loaded.performanceMode != com.example.model.PerformanceMode.LITE) {
                    gyroEngine.start()
                } else {
                    gyroEngine.stop()
                }
                resourceOptimizer.refresh(hardwareMonitor.state.value.batteryTempCelsius, loaded.lowPowerMode)
            }
        }
        viewModelScope.launch {
            hardwareMonitor.state.collect { hw ->
                resourceOptimizer.refresh(hw.batteryTempCelsius, _settings.value.lowPowerMode)
                _predictedApps.value = predictionEngine.predictTopApps(
                    limit = 4,
                    headphonesConnected = hw.headphonesConnected
                )
                _smartStack.value = predictionEngine.adaptiveDockRecommendation(hw.headphonesConnected)
            }
        }
        // Attach Firestore snapshot listeners only if signed in and local-only mode is off
        runCatching {
            if (!_settings.value.privacyLocalOnlyMode) {
                auth?.currentUser?.uid?.let { uid -> attachCloudListeners(uid) }
            }
        }
    }

    fun dismissCreatorSplash() {
        _splashVisible.value = false
    }

    fun replayCreatorSplash() {
        _overlay.value = ActiveOverlay.None
        _splashVisible.value = true
    }

    fun clearUsageHistory() {
        predictionEngine.clearAll()
        _predictedApps.value = predictionEngine.predictTopApps(limit = 4)
    }

    fun startSensors() {
        runCatching { hardwareMonitor.start() }
        if (_settings.value.privacyGyroEnabled && _settings.value.performanceMode != com.example.model.PerformanceMode.LITE) {
            runCatching { gyroEngine.start() }
        }
        resourceOptimizer.refresh(hardwareMonitor.state.value.batteryTempCelsius, _settings.value.lowPowerMode)
    }

    fun stopSensors() {
        runCatching { hardwareMonitor.stop() }
        runCatching { gyroEngine.stop() }
    }

    fun trimCaches() {
        resourceOptimizer.trimCaches()
    }

    fun updateSettings(updated: LauncherSettings) {
        _settings.value = updated
        haptics.enabled = updated.hapticsEnabled
        haptics.intensity = updated.hapticIntensity
        if (updated.privacyGyroEnabled && updated.performanceMode != com.example.model.PerformanceMode.LITE) {
            runCatching { gyroEngine.start() }
        } else {
            runCatching { gyroEngine.stop() }
        }
        if (updated.privacyLocalOnlyMode) {
            cloudListenersJob?.cancel()
        }
        resourceOptimizer.refresh(hardwareMonitor.state.value.batteryTempCelsius, updated.lowPowerMode)
        viewModelScope.launch { prefs.saveSettings(updated) }
    }

    private fun attachCloudListeners(uid: String) {
        val repo = cloudRepository ?: return
        cloudListenersJob?.cancel()
        cloudListenersJob = viewModelScope.launch {
            launch {
                runCatching {
                    repo.observeNotes(uid).collect { remoteNotes ->
                        if (remoteNotes.isNotEmpty()) _notes.value = remoteNotes
                    }
                }
            }
            launch {
                runCatching {
                    repo.observeReminders(uid).collect { remoteReminders ->
                        if (remoteReminders.isNotEmpty()) _reminders.value = remoteReminders
                    }
                }
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _cloudState.value = _cloudState.value.copy(isBusy = true, statusMessage = "Opening Google Sign-In...")
            when (val res = GoogleAuthHelper.signInWithGoogle(context)) {
                is AuthResult.Success -> {
                    val user = res.user
                    _cloudState.value = CloudSyncUiState(
                        signedInEmail = user.email,
                        signedInName = user.displayName ?: "Google User",
                        isBusy = false,
                        statusMessage = "Connected to Firestore. Use Backup or Restore to sync."
                    )
                    attachCloudListeners(user.uid)
                }
                AuthResult.Cancelled -> {
                    _cloudState.value = _cloudState.value.copy(
                        isBusy = false,
                        statusMessage = "Sign-in cancelled. Local launcher mode remains active."
                    )
                }
                is AuthResult.Error -> {
                    _cloudState.value = _cloudState.value.copy(
                        isBusy = false,
                        statusMessage = res.message
                    )
                }
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            cloudListenersJob?.cancel()
            GoogleAuthHelper.signOut(context)
            _cloudState.value = CloudSyncUiState(
                statusMessage = "Signed out. Switched back to local-only mode."
            )
        }
    }

    fun backupToCloud() {
        val repo = cloudRepository ?: return
        if (_settings.value.privacyLocalOnlyMode || repo.currentUserId() == null) return
        viewModelScope.launch {
            _cloudState.value = _cloudState.value.copy(isBusy = true, statusMessage = "Backing up settings, notes, reminders & ML stats...")
            val profileRes = repo.saveProfile(_settings.value)
            _notes.value.forEach { repo.upsertNote(it) }
            _reminders.value.forEach { repo.upsertReminder(it) }
            if (!_settings.value.privacyDisableUsageTracking) {
                predictionEngine.allCloudRecords().forEach { repo.upsertAppUsage(it) }
            }

            _cloudState.value = _cloudState.value.copy(
                isBusy = false,
                statusMessage = if (profileRes.isSuccess) {
                    "Backup completed to Firestore."
                } else {
                    "Backup failed: ${profileRes.exceptionOrNull()?.localizedMessage ?: "unknown error"}"
                }
            )
        }
    }

    fun restoreFromCloud() {
        val repo = cloudRepository ?: return
        if (_settings.value.privacyLocalOnlyMode || repo.currentUserId() == null) return
        viewModelScope.launch {
            _cloudState.value = _cloudState.value.copy(isBusy = true, statusMessage = "Restoring profile & ML stats from Firestore...")
            val profileRes = repo.fetchProfile(_settings.value)
            val usageRes = repo.fetchAllAppUsage()
            profileRes.getOrNull()?.let { restored ->
                updateSettings(restored)
            }
            usageRes.getOrNull()?.let { stats ->
                predictionEngine.mergeCloudStats(stats)
                _predictedApps.value = predictionEngine.predictTopApps(
                    limit = 4,
                    headphonesConnected = hardwareMonitor.state.value.headphonesConnected
                )
            }
            _cloudState.value = _cloudState.value.copy(
                isBusy = false,
                statusMessage = if (profileRes.isSuccess) {
                    "Restored from Firestore."
                } else {
                    "Restore failed: ${profileRes.exceptionOrNull()?.localizedMessage ?: "unknown error"}"
                }
            )
        }
    }

    fun setOverlay(target: ActiveOverlay) {
        _overlay.value = target
        if (target != ActiveOverlay.None) _jiggleMode.value = false
    }

    fun closeOverlay() {
        _overlay.value = ActiveOverlay.None
    }

    fun openFolder(folder: FolderData) {
        _overlay.value = ActiveOverlay.OpenFolder(folder)
    }

    fun openCategory(category: AppCategory, apps: List<AppId>) {
        _overlay.value = ActiveOverlay.OpenCategory(category, apps)
    }

    fun openApp(appId: AppId) {
        _overlay.value = ActiveOverlay.OpenApp(appId)
        if (!_settings.value.privacyDisableUsageTracking) {
            val record = predictionEngine.recordLaunch(appId)
            _predictedApps.value = predictionEngine.predictTopApps(
                limit = 4,
                headphonesConnected = hardwareMonitor.state.value.headphonesConnected
            )
            val repo = cloudRepository
            if (!_settings.value.privacyLocalOnlyMode && repo?.currentUserId() != null) {
                viewModelScope.launch { repo.upsertAppUsage(record) }
            }
        }
    }

    fun setJiggleMode(active: Boolean) {
        _jiggleMode.value = active
    }

    fun toggleIslandExpanded() {
        _islandExpanded.value = !_islandExpanded.value
    }

    fun toggleMusicPlay() {
        _isPlayingMusic.value = !_isPlayingMusic.value
    }

    // Control Center toggles
    fun toggleAirplane() {
        val s = _settings.value
        updateSettings(s.copy(airplaneMode = !s.airplaneMode))
    }

    fun toggleCellular() {
        val s = _settings.value
        updateSettings(s.copy(cellularEnabled = !s.cellularEnabled))
    }

    fun toggleWifi() {
        val s = _settings.value
        updateSettings(s.copy(wifiEnabled = !s.wifiEnabled))
    }

    fun toggleBluetooth() {
        val s = _settings.value
        updateSettings(s.copy(bluetoothEnabled = !s.bluetoothEnabled))
    }

    fun cycleAirDrop() {
        val entries = AirDropState.entries
        val next = entries[(entries.indexOf(_settings.value.airDropState) + 1) % entries.size]
        updateSettings(_settings.value.copy(airDropState = next))
    }

    fun cycleFocus() {
        val entries = FocusMode.entries
        val next = entries[(entries.indexOf(_settings.value.activeFocus) + 1) % entries.size]
        updateSettings(_settings.value.copy(activeFocus = next))
    }

    fun toggleMirroring() {
        val s = _settings.value
        updateSettings(s.copy(isScreenMirroring = !s.isScreenMirroring))
    }

    fun toggleDarkMode() {
        val s = _settings.value
        updateSettings(s.copy(darkGlassMode = !s.darkGlassMode))
    }

    fun toggleLowPower() {
        val s = _settings.value
        updateSettings(s.copy(lowPowerMode = !s.lowPowerMode))
    }

    fun toggleTorch() {
        systemController.toggleTorch()
    }

    fun toggleRotationLock(activity: Activity?) {
        systemController.toggleRotationLock(activity)
    }

    fun setBrightness(activity: Activity?, fraction: Float) {
        systemController.setWindowBrightness(activity, fraction)
    }

    fun setVolume(fraction: Float) {
        systemController.setVolume(fraction)
    }

    // Timer controls
    fun toggleTimer() {
        if (_timerRunning.value) {
            timerJob?.cancel()
            _timerRunning.value = false
        } else {
            _timerRunning.value = true
            timerJob = viewModelScope.launch {
                while (_timerRemaining.value > 0 && _timerRunning.value) {
                    delay(1000L)
                    _timerRemaining.value -= 1
                }
                if (_timerRemaining.value == 0) {
                    _timerRunning.value = false
                    haptics.successChime()
                }
            }
        }
    }

    fun resetTimer(seconds: Int) {
        timerJob?.cancel()
        _timerRunning.value = false
        _timerTotal.value = seconds
        _timerRemaining.value = seconds
    }

    // Notes & Reminders
    fun addNote(title: String, body: String) {
        val entry = NoteEntry(UUID.randomUUID().toString(), title, body, "Just now")
        _notes.value = listOf(entry) + _notes.value
        val repo = cloudRepository
        if (!_settings.value.privacyLocalOnlyMode && repo?.currentUserId() != null) {
            viewModelScope.launch { repo.upsertNote(entry) }
        }
    }

    fun addReminder(title: String) {
        val entry = ReminderEntry(UUID.randomUUID().toString(), title, false, "blue")
        _reminders.value = listOf(entry) + _reminders.value
        val repo = cloudRepository
        if (!_settings.value.privacyLocalOnlyMode && repo?.currentUserId() != null) {
            viewModelScope.launch { repo.upsertReminder(entry) }
        }
    }

    fun toggleReminder(id: String) {
        var updatedEntry: ReminderEntry? = null
        _reminders.value = _reminders.value.map {
            if (it.id == id) {
                val toggled = it.copy(isDone = !it.isDone)
                updatedEntry = toggled
                toggled
            } else it
        }
        val target = updatedEntry
        val repo = cloudRepository
        if (target != null && !_settings.value.privacyLocalOnlyMode && repo?.currentUserId() != null) {
            viewModelScope.launch { repo.upsertReminder(target) }
        }
    }

    // Spotlight Quick Answers (Firebase AI Logic: gemini-3.5-flash-lite)
    fun askSpotlightAi(query: String) {
        val repo = aiRepository
        if (repo == null) {
            _spotlightAiState.value = SpotlightAiState.Error("AI Quick Answers unavailable offline.")
            return
        }
        spotlightJob?.cancel()
        spotlightJob = viewModelScope.launch {
            _spotlightAiState.value = SpotlightAiState.Loading
            try {
                val result = repo.streamQuickAnswer(query) { partial ->
                    _spotlightAiState.value = SpotlightAiState.Streaming(partial)
                }
                _spotlightAiState.value = if (result.isNotBlank()) {
                    SpotlightAiState.Success(result)
                } else {
                    SpotlightAiState.Error("No answer returned. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Spotlight AI timed out", e)
                _spotlightAiState.value = SpotlightAiState.Error("Quick Answer timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Spotlight AI failed", e)
                _spotlightAiState.value = SpotlightAiState.Error(
                    e.localizedMessage ?: "Unable to reach Gemini right now."
                )
            }
        }
    }

    fun clearSpotlightAi() {
        spotlightJob?.cancel()
        _spotlightAiState.value = SpotlightAiState.Idle
    }

    // Copilot multi-turn streaming chat
    fun selectCopilotModel(choice: CopilotModelChoice) {
        _modelChoice.value = choice
    }

    fun selectCopilotRole(preset: CopilotRolePreset) {
        _rolePreset.value = preset
    }

    fun clearCopilotChat() {
        chatJob?.cancel()
        chatHistory.clear()
        _chatMessages.value = emptyList()
        _chatGenerating.value = false
    }

    fun sendCopilotMessage(userText: String) {
        if (userText.isBlank() || _chatGenerating.value) return
        val userMsg = CopilotChatMessage(UUID.randomUUID().toString(), true, userText)
        val botId = UUID.randomUUID().toString()
        _chatMessages.value = _chatMessages.value + userMsg + CopilotChatMessage(botId, false, "")
        _chatGenerating.value = true

        val repo = aiRepository
        if (repo == null) {
            _chatMessages.value = _chatMessages.value.map {
                if (it.id == botId) it.copy(text = "Copilot AI is unavailable offline right now.", isError = true) else it
            }
            _chatGenerating.value = false
            return
        }

        chatJob = viewModelScope.launch {
            try {
                val reply = repo.streamChatTurn(
                    history = chatHistory.toList(),
                    userMessage = userText,
                    modelChoice = _modelChoice.value,
                    rolePreset = _rolePreset.value
                ) { partial ->
                    _chatMessages.value = _chatMessages.value.map {
                        if (it.id == botId) it.copy(text = partial) else it
                    }
                }
                if (reply.isNotBlank()) {
                    chatHistory.add(content("user") { text(userText) })
                    chatHistory.add(content("model") { text(reply) })
                    _chatMessages.value = _chatMessages.value.map {
                        if (it.id == botId) it.copy(text = reply) else it
                    }
                    haptics.successChime()
                } else {
                    _chatMessages.value = _chatMessages.value.map {
                        if (it.id == botId) it.copy(text = "Model returned an empty response.", isError = true) else it
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Copilot timed out", e)
                _chatMessages.value = _chatMessages.value.map {
                    if (it.id == botId) it.copy(text = "Response timed out. Please try again.", isError = true) else it
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Copilot generation failed", e)
                _chatMessages.value = _chatMessages.value.map {
                    if (it.id == botId) it.copy(text = e.localizedMessage ?: "Generation failed.", isError = true) else it
                }
            } finally {
                _chatGenerating.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cloudListenersJob?.cancel()
        systemController.stopObserving()
        hardwareMonitor.stop()
        gyroEngine.stop()
    }
}
