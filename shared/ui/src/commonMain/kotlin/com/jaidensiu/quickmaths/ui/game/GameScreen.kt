package com.jaidensiu.quickmaths.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.jaidensiu.quickmaths.domain.HandwritingStroke
import com.jaidensiu.quickmaths.ui.components.HandwritingCanvas

@Composable
fun GameScreen(
    onGameFinished: (elapsedTimeMs: Long) -> Unit,
    onExitGame: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GameViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Swallow the back gesture; leaving the game is only possible via the pause menu.
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = !state.isFinished,
        onBackCompleted = {},
    )

    // Auto-pause when the app goes to the background so away-time doesn't count.
    LifecycleEventEffect(event = Lifecycle.Event.ON_STOP) {
        viewModel.onPause()
    }

    LaunchedEffect(key1 = state.isFinished) {
        if (state.isFinished) {
            onGameFinished(state.elapsedTimeMs)
        }
    }

    GameContent(
        state = state,
        onPause = viewModel::onPause,
        onResume = viewModel::onResume,
        onExitGame = onExitGame,
        onClear = viewModel::onClear,
        onStrokeStarted = viewModel::onStrokeStarted,
        onStrokeMoved = viewModel::onStrokeMoved,
        onStrokeFinished = viewModel::onStrokeFinished,
        onStrokeCancelled = viewModel::onStrokeCancelled,
        onCanvasSizeChanged = { size -> viewModel.onCanvasSizeChanged(size.width, size.height) },
        modifier = modifier,
    )
}

@Composable
fun GameContent(
    state: GameState,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onExitGame: () -> Unit,
    onClear: () -> Unit,
    onStrokeStarted: () -> Unit,
    onStrokeMoved: (speedPxPerMs: Float) -> Unit,
    onStrokeFinished: (HandwritingStroke) -> List<HandwritingStroke>,
    onStrokeCancelled: () -> Unit,
    onCanvasSizeChanged: (IntSize) -> Unit,
    modifier: Modifier = Modifier,
) {
    val canvas: @Composable (Modifier) -> Unit = { canvasModifier ->
        HandwritingCanvas(
            strokes = state.strokes,
            questionNumber = state.questionNumber,
            onStrokeFinished = onStrokeFinished,
            onStrokeStarted = onStrokeStarted,
            onStrokeMoved = onStrokeMoved,
            onStrokeCancelled = onStrokeCancelled,
            modifier = canvasModifier.onSizeChanged(onCanvasSizeChanged),
            strokeWidth = 4.dp,
            strokeColor = MaterialTheme.colorScheme.onSurface,
        )
    }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        when {
            state.isFinished -> Unit

            state.isPaused -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues = innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "Paused",
                        style = MaterialTheme.typography.displayMedium,
                    )
                    Button(
                        onClick = onResume,
                        modifier = Modifier.padding(top = 16.dp),
                    ) {
                        Text(text = "Resume")
                    }
                    TextButton(onClick = onExitGame) {
                        Text(text = "Exit")
                    }
                }
            }

            else -> {
                val windowWidth = LocalWindowInfo.current.containerSize.width
                val isExpandedWidth = with(LocalDensity.current) { windowWidth.toDp() >= 840.dp }

                Column(
                    modifier = Modifier.padding(paddingValues = innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${state.questionNumber} / ${state.totalQuestions}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.align(alignment = Alignment.Center),
                        )
                        TextButton(
                            onClick = onPause,
                            modifier = Modifier
                                .align(alignment = Alignment.CenterEnd)
                                .padding(end = 8.dp),
                        ) {
                            Text(text = "Pause")
                        }
                    }
                    if (isExpandedWidth) {
                        Row(modifier = Modifier.weight(weight = 1f)) {
                            Column(
                                modifier = Modifier
                                    .weight(weight = 2f)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = state.question?.text.orEmpty(),
                                    style = MaterialTheme.typography.displayMedium,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Your answer:",
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                    Text(
                                        text = state.recognizedText,
                                        style = MaterialTheme.typography.headlineLarge,
                                        modifier = Modifier.padding(start = 8.dp),
                                    )
                                }
                                TextButton(
                                    onClick = onClear,
                                    modifier = Modifier.padding(top = 8.dp),
                                    enabled = state.strokes.isNotEmpty(),
                                ) {
                                    Text(
                                        text = "Clear",
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }
                            }
                            canvas(Modifier.weight(weight = 3f))
                        }
                    } else {
                        Text(
                            text = state.question?.text.orEmpty(),
                            style = MaterialTheme.typography.displayMedium,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Your answer:",
                                modifier = Modifier.padding(start = 8.dp),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = state.recognizedText,
                                style = MaterialTheme.typography.headlineLarge,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                            Spacer(modifier = Modifier.weight(weight = 1f))
                            TextButton(
                                onClick = onClear,
                                modifier = Modifier.padding(end = 8.dp),
                                enabled = state.strokes.isNotEmpty(),
                            ) {
                                Text(
                                    text = "Clear",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                        }
                        canvas(Modifier.weight(weight = 1f))
                    }
                }
            }
        }
    }
}
