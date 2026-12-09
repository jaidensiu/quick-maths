@file:OptIn(ExperimentalMaterial3Api::class)

package com.jaidensiu.quickmaths.ui.start

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.jaidensiu.quickmaths.R
import com.jaidensiu.quickmaths.domain.GameMode
import com.jaidensiu.quickmaths.ui.shared.formatElapsedTime
import com.slack.circuit.runtime.ui.Ui

@Composable
fun StartScreen(
    onStartGame: (GameMode) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StartViewModel = hiltViewModel(),
) {
    val presenter = StartPresenter(viewModel, onStartGame, onOpenSettings)
    StartUi.Content(presenter.present(), modifier)
}

internal object StartUi : Ui<StartState> {
    @Composable
    override fun Content(state: StartState, modifier: Modifier) {
        StartContent(state, modifier)
    }
}

@Composable
fun StartContent(state: StartState, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {},
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(StartEvent.Settings) }) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.sad_man_playing_qm),
                contentDescription = null,
                colorFilter = ColorFilter.tint(color = MaterialTheme.colorScheme.onBackground),
                modifier = Modifier
                    .width(width = 200.dp)
                    .padding(bottom = 16.dp),
            )
            Text(
                text = "Quick Maths",
                style = MaterialTheme.typography.displayMedium,
            )
            ModePicker(
                selected = state.mode,
                onSelect = { state.eventSink(StartEvent.SelectMode(it)) },
            )
            state.bestTimeMs?.let { bestTimeMs ->
                Text(
                    text = "Best time: ${bestTimeMs.formatElapsedTime()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
            Button(
                onClick = { state.eventSink(StartEvent.Play) },
                enabled = state.canStart,
                modifier = Modifier.padding(top = 16.dp),
            ) {
                Text(
                    text = when (state.modelStatus) {
                        ModelStatus.LOADING -> "Loading model..."
                        ModelStatus.OFFLINE -> "No connection"
                        ModelStatus.READY -> "Start game"
                        ModelStatus.ERROR -> "Model loading error"
                    },
                )
            }
            when (state.modelStatus) {
                ModelStatus.OFFLINE -> Text(
                    text = "Connect to the internet to download the handwriting model",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp),
                )

                ModelStatus.ERROR -> {
                    Text(
                        text = "Couldn't download the handwriting model",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                    TextButton(onClick = { state.eventSink(StartEvent.Retry) }) {
                        Text(text = "Retry")
                    }
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun ModePicker(selected: GameMode, onSelect: (GameMode) -> Unit) {
    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(selected.label, style = MaterialTheme.typography.titleMedium)
        FlowRow(
            modifier = Modifier.padding(top = 8.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            GameMode.entries.forEach { mode ->
                val active = mode == selected
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (active) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                ) {
                    Box(
                        modifier = Modifier
                            .selectable(
                                selected = active,
                                role = Role.RadioButton,
                                onClick = { onSelect(mode) },
                            )
                            .semantics { contentDescription = mode.label }
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = mode.operation?.symbol ?: mode.label,
                            style = if (mode.operation == null) {
                                MaterialTheme.typography.labelLarge
                            } else {
                                MaterialTheme.typography.titleLarge
                            },
                        )
                    }
                }
            }
        }
    }
}
