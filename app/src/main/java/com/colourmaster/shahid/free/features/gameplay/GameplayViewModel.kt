package com.colourmaster.shahid.free.features.gameplay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.colourmaster.shahid.free.core.common.DateUtils
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.engine.ProgressionManager
import com.colourmaster.shahid.free.game.engine.MoveOutcome
import com.colourmaster.shahid.free.game.generator.LevelGenerator
import com.colourmaster.shahid.free.game.models.BoosterType
import com.colourmaster.shahid.free.game.models.GameMode
import com.colourmaster.shahid.free.game.models.GameState
import com.colourmaster.shahid.free.game.models.GameStatus
import com.colourmaster.shahid.free.game.solver.BallSortSolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class GameplayUiState(
    val isLoading: Boolean = true,
    val gameState: GameState? = null,
    val errorMessage: String? = null,
    val invalidShakeTubeIndex: Int? = null,
    val invalidShakeCounter: Int = 0,
    val coinsEarnedOnWin: Int = 0,
    val isAutoSorting: Boolean = false
)

class GameplayViewModel(
    private val container: AppContainer,
    private val mode: GameMode,
    private val levelId: Int,
    private val resumeSaved: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameplayUiState())
    val uiState: StateFlow<GameplayUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    val boosters: StateFlow<Map<BoosterType, Int>> = container.economyRepository.observeBoosters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val stats = container.gameRepository.observeStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val settings: StateFlow<AppSettings> = container.settingsDataStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private var timerJob: Job? = null
    private var outcomeRecorded = false

    init {
        loadGame()
        container.soundManager.startAmbientMusic()
    }

    override fun onCleared() {
        super.onCleared()
        container.soundManager.stopAmbientMusic()
    }

    private fun loadGame() {
        viewModelScope.launch {
            _uiState.value = GameplayUiState(isLoading = true)
            outcomeRecorded = false
            if (!container.gameRepository.isLevelUnlocked(mode, levelId)) {
                _uiState.value = GameplayUiState(
                    isLoading = false,
                    errorMessage = if (levelId !in 1..ProgressionManager.MAX_LEVEL_ID) {
                        "Invalid level #$levelId."
                    } else {
                        ProgressionManager.unlockRequirementMessage(levelId)
                    }
                )
                return@launch
            }
            val loaded = withContext(Dispatchers.Default) {
                if (resumeSaved) {
                    container.gameRepository.getActiveGame()?.takeIf { it.status == GameStatus.PLAYING }
                } else {
                    null
                } ?: run {
                    val dateKey = if (mode == GameMode.DAILY_CHALLENGE) DateUtils.todayKey() else null
                    val config = LevelGenerator.generateLevel(levelId = levelId, mode = mode, dateKey = dateKey)
                    BallSortEngine.createInitialState(config)
                }
            }
            _uiState.value = GameplayUiState(isLoading = false, gameState = loaded)
            container.gameRepository.saveActiveGame(loaded)
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value.gameState ?: continue
                if (current.status == GameStatus.PLAYING && !_uiState.value.isAutoSorting) {
                    val ticked = BallSortEngine.tickTimer(current)
                    _uiState.value = _uiState.value.copy(gameState = ticked)
                    if (ticked.status == GameStatus.FAILED_TIME && !outcomeRecorded) {
                        outcomeRecorded = true
                        container.soundManager.playFail()
                        container.hapticManager.vibrateInvalid()
                        container.gameRepository.recordLevelFailure(ticked)
                    }
                }
            }
        }
    }

    fun onTubeTap(tubeIndex: Int) {
        val current = _uiState.value.gameState ?: return
        if (current.status != GameStatus.PLAYING || _uiState.value.isAutoSorting) return
        val currentSettings = settings.value
        if (!currentSettings.tapToMoveEnabled) return

        val selected = current.selectedTubeIndex
        if (selected == null) {
            val tube = current.tubes.getOrNull(tubeIndex) ?: return
            if (tube.balls.isEmpty() || tube.topBall?.isHidden == true) {
                triggerInvalid(tubeIndex, "Tube is empty")
                return
            }
            container.soundManager.playSelect()
            container.hapticManager.vibrateLight()

            if (currentSettings.autoSelectMatchingDestination) {
                val valid = BallSortEngine.validDestinationsFor(current, tubeIndex)
                val nonEmptyMatches = valid.filter { current.tubes[it].balls.isNotEmpty() }
                if (nonEmptyMatches.size == 1) {
                    executeMove(current, tubeIndex, nonEmptyMatches.first())
                    return
                }
            }

            _uiState.value = _uiState.value.copy(
                gameState = current.copy(selectedTubeIndex = tubeIndex, hintedMove = null)
            )
        } else if (selected == tubeIndex) {
            container.soundManager.playSelect()
            _uiState.value = _uiState.value.copy(
                gameState = current.copy(selectedTubeIndex = null)
            )
        } else {
            executeMove(current, selected, tubeIndex)
        }
    }

    fun onDragMove(fromIndex: Int, toIndex: Int) {
        val current = _uiState.value.gameState ?: return
        if (current.status != GameStatus.PLAYING || _uiState.value.isAutoSorting) return
        executeMove(current, fromIndex, toIndex)
    }

    private fun executeMove(state: GameState, fromIndex: Int, toIndex: Int) {
        when (val outcome = BallSortEngine.applyMove(state, fromIndex, toIndex)) {
            is MoveOutcome.Success -> {
                val next = outcome.newState
                _uiState.value = _uiState.value.copy(gameState = next)
                viewModelScope.launch {
                    if (next.status == GameStatus.WON) {
                        handleWin(next)
                    } else if (next.status == GameStatus.FAILED_MOVES) {
                        handleLoss(next)
                    } else {
                        container.soundManager.playMove()
                        if (settings.value.reducedMotion) {
                            if (BallSortEngine.isTubeComplete(next.tubes, toIndex)) {
                                container.soundManager.playTubeComplete()
                            } else {
                                container.soundManager.playDrop()
                            }
                        }
                        container.hapticManager.vibrateSuccess()
                        container.gameRepository.saveActiveGame(next)
                    }
                }
            }
            is MoveOutcome.Failure -> {
                triggerInvalid(toIndex, outcome.reason.message)
                _uiState.value = _uiState.value.copy(
                    gameState = state.copy(selectedTubeIndex = null)
                )
            }
        }
    }

    private fun triggerInvalid(tubeIndex: Int, message: String) {
        container.soundManager.playInvalid()
        container.hapticManager.vibrateInvalid()
        _uiState.value = _uiState.value.copy(
            invalidShakeTubeIndex = tubeIndex,
            invalidShakeCounter = _uiState.value.invalidShakeCounter + 1
        )
        _events.tryEmit(message)
    }

    private suspend fun handleWin(wonState: GameState) {
        if (outcomeRecorded) return
        outcomeRecorded = true
        container.soundManager.playWin()
        container.hapticManager.vibrateSuccess()
        val coins = container.gameRepository.recordLevelWin(wonState)
        if (coins > 0) {
            delay(320L)
            container.soundManager.playCoin()
        }
        _uiState.value = _uiState.value.copy(coinsEarnedOnWin = coins)
    }

    private suspend fun handleLoss(lostState: GameState) {
        if (outcomeRecorded) return
        outcomeRecorded = true
        container.soundManager.playFail()
        container.hapticManager.vibrateInvalid()
        container.gameRepository.recordLevelFailure(lostState)
    }

    fun pauseGame() {
        val current = _uiState.value.gameState ?: return
        if (current.status == GameStatus.PLAYING) {
            val paused = current.copy(status = GameStatus.PAUSED)
            _uiState.value = _uiState.value.copy(gameState = paused)
            container.soundManager.stopAmbientMusic()
            viewModelScope.launch { container.gameRepository.saveActiveGame(paused) }
        }
    }

    fun resumeGame() {
        val current = _uiState.value.gameState ?: return
        if (current.status == GameStatus.PAUSED) {
            val resumed = current.copy(status = GameStatus.PLAYING)
            _uiState.value = _uiState.value.copy(gameState = resumed)
            container.soundManager.startAmbientMusic()
        }
    }

    fun restartLevel() {
        val current = _uiState.value.gameState ?: return
        outcomeRecorded = false
        val reset = BallSortEngine.restart(current)
        _uiState.value = _uiState.value.copy(gameState = reset, coinsEarnedOnWin = 0)
        container.soundManager.playButton()
        container.soundManager.startAmbientMusic()
        viewModelScope.launch { container.gameRepository.saveActiveGame(reset) }
    }

    fun loadNextLevel() {
        val current = _uiState.value.gameState ?: return
        val nextId = current.levelConfig.levelId + 1
        viewModelScope.launch {
            if (nextId > ProgressionManager.MAX_LEVEL_ID) {
                _events.emit("You completed all ${ProgressionManager.MAX_LEVEL_ID} levels in ${current.levelConfig.mode.title}!")
                return@launch
            }
            if (!container.gameRepository.isLevelUnlocked(current.levelConfig.mode, nextId)) {
                _events.emit(ProgressionManager.unlockRequirementMessage(nextId))
                return@launch
            }
            _uiState.value = GameplayUiState(isLoading = true)
            outcomeRecorded = false
            val nextState = withContext(Dispatchers.Default) {
                val cfg = LevelGenerator.generateLevel(levelId = nextId, mode = current.levelConfig.mode)
                BallSortEngine.createInitialState(cfg)
            }
            _uiState.value = GameplayUiState(isLoading = false, gameState = nextState)
            container.soundManager.playLevelStart()
            container.gameRepository.saveActiveGame(nextState)
        }
    }

    fun useBooster(type: BoosterType) {
        val current = _uiState.value.gameState ?: return
        if (current.status != GameStatus.PLAYING || _uiState.value.isAutoSorting) return

        viewModelScope.launch {
            when (type) {
                BoosterType.UNDO -> {
                    if (!current.canUndo) {
                        _events.emit("No moves to undo")
                        return@launch
                    }
                }
                BoosterType.EXTRA_TUBE -> {
                    if (current.extraTubeAdded) {
                        _events.emit("Extra tube already added for this level")
                        return@launch
                    }
                }
                BoosterType.REVEAL_BALL -> {
                    val hasHidden = current.tubes.any { t -> t.balls.any { it.isHidden } }
                    if (!hasHidden) {
                        _events.emit("No hidden mystery balls on the board")
                        return@launch
                    }
                }
                BoosterType.REMOVE_BALL -> {
                    val hasRemovable = current.tubes.indices.any {
                        current.tubes[it].balls.isNotEmpty() && !BallSortEngine.isTubeComplete(current.tubes, it)
                    }
                    if (!hasRemovable) {
                        _events.emit("No removable balls available")
                        return@launch
                    }
                }
                else -> Unit
            }

            val consumed = container.economyRepository.consumeBooster(type)
            if (!consumed) {
                _events.emit("Out of ${type.shortLabel}! Visit Booster Shop to buy more.")
                return@launch
            }

            container.gameRepository.recordBoosterUsage(type)
            container.soundManager.playBooster()
            container.hapticManager.vibrateSuccess()

            when (type) {
                BoosterType.UNDO -> {
                    val undone = BallSortEngine.undo(current)
                    if (undone != null) {
                        _uiState.value = _uiState.value.copy(gameState = undone)
                        container.gameRepository.saveActiveGame(undone)
                    }
                }
                BoosterType.EXTRA_TUBE -> {
                    val added = BallSortEngine.addExtraTube(current)
                    if (added != null) {
                        _uiState.value = _uiState.value.copy(gameState = added)
                        container.gameRepository.saveActiveGame(added)
                    }
                }
                BoosterType.HINT -> {
                    val hint = withContext(Dispatchers.Default) { BallSortSolver.findHint(current) }
                    if (hint != null) {
                        val updated = current.copy(
                            hintedMove = hint,
                            selectedTubeIndex = hint.fromTubeIndex,
                            usedHintsCount = current.usedHintsCount + 1,
                            usedBoostersCount = current.usedBoostersCount + 1
                        )
                        _uiState.value = _uiState.value.copy(gameState = updated)
                        _events.emit("Hint: Move from Tube ${hint.fromTubeIndex + 1} to Tube ${hint.toTubeIndex + 1}")
                    } else {
                        _events.emit("No hint available; try Shuffle or Extra Tube")
                    }
                }
                BoosterType.SHUFFLE -> {
                    val shuffled = withContext(Dispatchers.Default) { LevelGenerator.safeShuffle(current) }
                    if (shuffled != null) {
                        _uiState.value = _uiState.value.copy(gameState = shuffled)
                        container.gameRepository.saveActiveGame(shuffled)
                        _events.emit("Board safely shuffled!")
                    } else {
                        _events.emit("Board cannot be shuffled further")
                    }
                }
                BoosterType.REMOVE_BALL -> {
                    val removed = BallSortEngine.removeTopBall(current, current.selectedTubeIndex)
                    if (removed != null) {
                        _uiState.value = _uiState.value.copy(gameState = removed)
                        if (removed.status == GameStatus.WON) handleWin(removed)
                        else container.gameRepository.saveActiveGame(removed)
                    }
                }
                BoosterType.REVEAL_BALL -> {
                    val revealed = BallSortEngine.revealHiddenBalls(current, maxToReveal = 2)
                    if (revealed != null) {
                        _uiState.value = _uiState.value.copy(gameState = revealed)
                        container.gameRepository.saveActiveGame(revealed)
                        _events.emit("Revealed hidden mystery balls!")
                    }
                }
                BoosterType.AUTO_SORT -> {
                    runAutoSortSteps(current)
                }
            }
        }
    }

    private suspend fun runAutoSortSteps(startState: GameState) {
        val solution = withContext(Dispatchers.Default) {
            BallSortSolver.solve(startState.tubes, maxVisitedStates = 12000)
        }
        if (solution.isNullOrEmpty()) {
            _events.emit("No auto-sort path found from current state")
            return
        }
        _uiState.value = _uiState.value.copy(isAutoSorting = true)
        var working = startState.copy(usedBoostersCount = startState.usedBoostersCount + 1)
        val stepsToRun = solution.take(4)
        for ((from, to) in stepsToRun) {
            val outcome = BallSortEngine.applyMove(working, from, to)
            if (outcome is MoveOutcome.Success) {
                working = outcome.newState
                _uiState.value = _uiState.value.copy(gameState = working)
                container.soundManager.playMove()
                if (working.status == GameStatus.WON) {
                    _uiState.value = _uiState.value.copy(isAutoSorting = false)
                    handleWin(working)
                    return
                }
                delay(280L)
            } else {
                break
            }
        }
        _uiState.value = _uiState.value.copy(isAutoSorting = false)
        container.gameRepository.saveActiveGame(working)
    }

    class Factory(
        private val container: AppContainer,
        private val mode: GameMode,
        private val levelId: Int,
        private val resumeSaved: Boolean
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameplayViewModel(container, mode, levelId, resumeSaved) as T
        }
    }
}
