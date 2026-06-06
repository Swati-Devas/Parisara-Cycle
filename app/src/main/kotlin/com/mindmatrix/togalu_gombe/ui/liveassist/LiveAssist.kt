package com.mindmatrix.parisara_cycle.ui.liveassist

import androidx.lifecycle.*
import com.mindmatrix.parisara_cycle.data.db.entities.Scene
import com.mindmatrix.parisara_cycle.data.repository.SceneRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ── ViewModel ─────────────────────────────────────────────────────────────────
class LiveAssistViewModel(private val repository: SceneRepository) : ViewModel() {

    val playNames: StateFlow<List<String>> =
        repository.getAllPlayNames()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPlay = MutableStateFlow("Ramayana")
    val selectedPlay: StateFlow<String> = _selectedPlay.asStateFlow()

    val scenes: StateFlow<List<Scene>> = _selectedPlay
        .flatMapLatest { play -> repository.getScenesByPlay(play) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    fun selectPlay(play: String) {
        _selectedPlay.value = play
        _currentIndex.value = 0
    }

    fun nextScene()     { if (_currentIndex.value < scenes.value.size - 1) _currentIndex.value++ }
    fun previousScene() { if (_currentIndex.value > 0) _currentIndex.value-- }
}

class LiveAssistViewModelFactory(private val repo: SceneRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return LiveAssistViewModel(repo) as T
    }
}

// ────────────────────────────────────────────────────────────────────────────
// Screens
// ────────────────────────────────────────────────────────────────────────────

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindmatrix.parisara_cycle.data.db.entities.Scene
import com.mindmatrix.parisara_cycle.data.repository.SceneRepository

// ── Play Selection Screen ─────────────────────────────────────────────────────
@Composable
fun LiveAssistScreen(
    repository    : SceneRepository,
    onPlaySelected: (String) -> Unit
) {
    val plays = listOf("Ramayana", "Mahabharata", "Vishnu Purana")

    Column(
        modifier             = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment  = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text  = "\uD83C\uDFAD Live Assist",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text  = "Select a play to begin",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(40.dp))

        plays.forEach { play ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onPlaySelected(play) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier            = Modifier.padding(20.dp),
                    verticalAlignment   = Alignment.CenterVertically
                ) {
                    Text(
                        text     = when (play) {
                            "Ramayana"     -> "\uD83C\uDFF9"
                            "Mahabharata"  -> "⚔\uFE0F"
                            else           -> "\uD83C\uDF0A"
                        },
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = play, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text  = when (play) {
                                "Ramayana"    -> "12 scenes · The journey of Rama"
                                "Mahabharata" -> "Coming soon"
                                else          -> "Coming soon"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

// ── Scene-by-Scene Screen ─────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayScenesScreen(
    playName   : String,
    repository : SceneRepository,
    onBack     : () -> Unit
) {
    val vm: LiveAssistViewModel = viewModel(factory = LiveAssistViewModelFactory(repository))

    LaunchedEffect(playName) { vm.selectPlay(playName) }

    val scenes       by vm.scenes.collectAsState()
    val currentIndex by vm.currentIndex.collectAsState()
    val scene        = scenes.getOrNull(currentIndex)

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text(playName, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Scene progress bar
            if (scenes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress   = { (currentIndex + 1).toFloat() / scenes.size },
                    modifier   = Modifier.fillMaxWidth().height(6.dp).clip(MaterialTheme.shapes.small),
                    color      = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text  = "Scene ${currentIndex + 1} of ${scenes.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (scene != null) {
                SceneCard(scene = scene)
            } else {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation buttons
            Row(
                modifier            = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick  = { vm.previousScene() },
                    enabled  = currentIndex > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Previous")
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick  = { vm.nextScene() },
                    enabled  = currentIndex < scenes.size - 1,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Next")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Next")
                }
            }
        }
    }
}

@Composable
fun SceneCard(scene: Scene) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(6.dp),
        shape     = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp)) {

            // Scene badge
            Surface(
                color  = MaterialTheme.colorScheme.primaryContainer,
                shape  = MaterialTheme.shapes.small
            ) {
                Text(
                    text     = "Scene ${scene.sceneNumber}",
                    style    = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title EN
            Text(
                text  = scene.titleEn,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // Title KN
            Text(
                text  = scene.titleKn,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Divider(
                modifier  = Modifier.padding(vertical = 16.dp),
                color     = MaterialTheme.colorScheme.outline,
                thickness = 1.dp
            )

            // English summary
            Text(
                text  = "Summary (English)",
                style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text  = scene.summaryEn,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Kannada summary
            Text(
                text  = "ಸಾರಾಂಶ (ಕನ್ನಡ)",
                style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text  = scene.summaryKn,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
