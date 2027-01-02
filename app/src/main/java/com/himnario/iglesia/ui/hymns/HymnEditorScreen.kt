package com.himnario.iglesia.ui.hymns

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.himnario.iglesia.ui.AppViewModelProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HymnEditorScreen(
    onClose: () -> Unit,
    viewModel: HymnEditorViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showChordDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.saved) {
        if (state.saved) onClose()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.isEditing) "Editar himno" else "Nuevo himno",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    TextButton(onClick = viewModel::save, enabled = !state.isLoading) {
                        Text(
                            text = "Guardar",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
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
        if (state.isLoading) return@Scaffold
        val form = state.form
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionLabel("Identidad")
            OutlinedTextField(
                value = form.title,
                onValueChange = viewModel::onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre del himno *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = form.category,
                onValueChange = viewModel::onCategoryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Categoría") },
                placeholder = { Text("Adoración, Alabanza, Coro...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            if (state.categories.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.categories.forEach { category ->
                        AssistChip(
                            onClick = { viewModel.onCategoryChange(category) },
                            label = { Text(category) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }
            OutlinedTextField(
                value = form.author,
                onValueChange = viewModel::onAuthorChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Autor") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = form.location,
                onValueChange = viewModel::onLocationChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ubicación") },
                placeholder = { Text("Himno 25, culto de adoración...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = form.verses,
                onValueChange = viewModel::onVersesChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Versículo bíblico") },
                placeholder = { Text("Juan 3:16 · «Porque de tal manera amó Dios...»") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                SectionLabel("Letra y acordes", modifier = Modifier.weight(1f))
                AssistChip(
                    onClick = { showChordDialog = true },
                    label = { Text("Insertar acorde") },
                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                    shape = RoundedCornerShape(50)
                )
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Text(
                    text = "Escribe el acorde entre corchetes justo antes de la sílaba donde cambia. " +
                        "Ejemplo: [G]Santo, [C]santo, [D]santo es el [G]Señor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
            OutlinedTextField(
                value = TextFieldValue(text = form.lyrics, selection = state.lyricsSelection),
                onValueChange = { value -> viewModel.onLyricsChange(value.text, value.selection) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Letra del himno *") },
                placeholder = { Text("Escribe aquí la letra con sus acordes") },
                minLines = 10,
                shape = RoundedCornerShape(14.dp)
            )
            if (state.error != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = state.error.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }
        }
    }

    if (showChordDialog) {
        ChordPickerDialog(
            onDismiss = { showChordDialog = false },
            onInsert = { chord ->
                viewModel.insertChord(chord)
                showChordDialog = false
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChordPickerDialog(
    onDismiss: () -> Unit,
    onInsert: (String) -> Unit
) {
    val notes = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    val qualities = listOf("", "m", "7", "m7", "maj7", "sus4", "add9", "dim")
    var note by remember { mutableStateOf("G") }
    var quality by remember { mutableStateOf("") }
    val chord = note + quality

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Insertar acorde") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Acorde: ${chord.ifBlank { "-" }}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    notes.forEach { n ->
                        FilterChip(
                            selected = n == note,
                            onClick = { note = n },
                            label = { Text(n) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    qualities.forEach { q ->
                        FilterChip(
                            selected = q == quality,
                            onClick = { quality = q },
                            label = { Text(if (q.isEmpty()) "mayor" else q) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
                Text(
                    text = "Se insertará [$chord] donde esté el cursor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onInsert(chord) }) { Text("Insertar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
