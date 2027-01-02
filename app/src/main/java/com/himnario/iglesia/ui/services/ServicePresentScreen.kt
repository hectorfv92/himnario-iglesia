package com.himnario.iglesia.ui.services

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.ui.AppViewModelProvider
import com.himnario.iglesia.ui.components.ChordLyrics
import com.himnario.iglesia.ui.theme.GoldLight

/**
 * "Modo culto": muestra los himnos del culto en orden, a pantalla completa,
 * con letra grande, acordes, transporte y navegación entre himnos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicePresentScreen(
    onClose: () -> Unit,
    viewModel: ServicePresentViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current

    // La pantalla sigue encendida mientras se está presentando el culto.
    DisposableEffect(Unit) {
        val previous = view.keepScreenOn
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = previous }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.service?.name ?: "Modo culto",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (state.churchName.isNotBlank()) {
                            Text(
                                text = state.churchName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Salir del modo culto")
                    }
                },
                actions = {
                    if (state.hymns.isNotEmpty() && !state.isFinished && !state.isLoading) {
                        Text(
                            text = "${state.index + 1} / ${state.hymns.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        val hymn = state.current
        val service = state.service
        when {
            state.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )

            state.missing || service == null -> CenteredMessage(
                message = "El culto ya no existe.",
                buttonText = "Volver",
                onButton = onClose,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )

            state.hymns.isEmpty() -> CenteredMessage(
                message = "Este culto aún no tiene himnos.",
                buttonText = "Volver al orden",
                onButton = onClose,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )

            state.isFinished -> FinishedView(
                serviceName = service.name,
                hymns = state.hymns,
                onRestart = viewModel::restart,
                onClose = onClose,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )

            hymn != null -> PresentContent(
                state = state,
                hymn = hymn,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                onPrevious = viewModel::previous,
                onNext = viewModel::next,
                onToggleChords = viewModel::toggleChords,
                onTransposeUp = viewModel::transposeUp,
                onTransposeDown = viewModel::transposeDown,
                onResetTranspose = viewModel::resetTranspose
            )
        }
    }
}

@Composable
private fun PresentContent(
    state: ServicePresentUiState,
    hymn: Hymn,
    modifier: Modifier = Modifier,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleChords: () -> Unit,
    onTransposeUp: () -> Unit,
    onTransposeDown: () -> Unit,
    onResetTranspose: () -> Unit
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(state.index) {
        scrollState.scrollTo(0)
    }

    Column(modifier = modifier) {
        LinearProgressIndicator(
            progress = { (state.index + 1).toFloat() / state.hymns.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp)
                .padding(top = 14.dp, bottom = 20.dp)
        ) {
            Text(
                text = "HIMNO ${state.index + 1} DE ${state.hymns.size}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = hymn.title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            val metaItems = buildList {
                if (hymn.category.isNotBlank()) add(hymn.category)
                if (hymn.author.isNotBlank()) add(hymn.author)
                if (hymn.location.isNotBlank()) add(hymn.location)
            }
            if (metaItems.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = metaItems.joinToString("  ·  "),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            if (hymn.verses.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "PALABRA",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = hymn.verses,
                            style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (hymn.hasChords) {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = state.showChords,
                        onClick = onToggleChords,
                        label = { Text(if (state.showChords) "Acordes visibles" else "Acordes ocultos") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                        )
                    )
                    Spacer(Modifier.weight(1f))
                    if (state.semitones != 0) {
                        TextButton(onClick = onResetTranspose) { Text("Original") }
                    }
                }
                if (state.showChords) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Tono",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        FilledTonalButton(
                            onClick = onTransposeDown,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.width(44.dp)
                        ) { Text("−", style = MaterialTheme.typography.titleLarge) }
                        Text(
                            text = transposeLabel(state.semitones),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        FilledTonalButton(
                            onClick = onTransposeUp,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.width(44.dp)
                        ) { Text("+", style = MaterialTheme.typography.titleLarge) }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(modifier = Modifier.padding(18.dp)) {
                    ChordLyrics(
                        lyrics = hymn.lyrics,
                        showChords = state.showChords && hymn.hasChords,
                        semitones = state.semitones
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = state.index > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Anterior") }
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text(if (state.hasNext) "Siguiente" else "Finalizar") }
            }
        }
    }
}

private fun transposeLabel(semitones: Int): String = when {
    semitones == 0 -> "Original"
    semitones > 0 -> "+$semitones semitonos"
    else -> "$semitones semitonos"
}

@Composable
private fun FinishedView(
    serviceName: String,
    hymns: List<Hymn>,
    onRestart: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(top = 26.dp, bottom = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxSize()
            ) {}
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Culto finalizado",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = serviceName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.tertiary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (hymns.size == 1) "Se cantó 1 himno." else "Se cantaron ${hymns.size} himnos.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ORDEN CANTADO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                hymns.forEachIndexed { index, hymn ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.width(26.dp)
                        )
                        Text(
                            text = hymn.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) { Text("Volver a ver el orden") }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) { Text("Salir") }
    }
}

@Composable
private fun CenteredMessage(
    message: String,
    buttonText: String,
    onButton: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onButton) { Text(buttonText) }
    }
}
